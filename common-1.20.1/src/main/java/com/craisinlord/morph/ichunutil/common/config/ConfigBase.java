package com.craisinlord.morph.ichunutil.common.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.google.common.collect.Ordering;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.craisinlord.morph.ichunutil.common.config.annotations.CategoryDivider;
import com.craisinlord.morph.ichunutil.common.config.annotations.Prop;
import com.craisinlord.morph.ichunutil.common.iChunUtil;
import com.craisinlord.morph.platform.PlatformHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiFunction;

// on night-config now instead of ModConfigSpec so fabric can use it too
public abstract class ConfigBase
        implements Comparable<ConfigBase>
{
    @Prop //this annotation is here because I am lazy. Never move this field/annotation combo. EVER. EVER EVER. EVER EVER EVER. This provides the default Prop settings.
    public static final Set<ConfigBase> CONFIGS = Collections.<ConfigBase>synchronizedSet(new TreeSet<>(Comparator.naturalOrder())); //generic required to compile
    public static final HashMap<String, BiFunction<Object, Object, Boolean>> GUI_ELEMENT_OVERRIDES = new HashMap<>();

    private @Nullable String fileName;
    public final @Nonnull TreeMap<String, HashSet<ValueWrapper<?>>> values = new TreeMap<>(Ordering.natural()); //category to value

    private boolean init;
    private CommentedFileConfig config;

    public ConfigBase()
    {
        CONFIGS.add(this);
    }

    public ConfigBase(@Nonnull String fileName)
    {
        this.fileName = fileName;
        CONFIGS.add(this);
    }

    public <T extends ConfigBase> T init()
    {
        init = true;

        if(fileName == null)
        {
            fileName = getModId() + ".toml";
        }

        java.nio.file.Path path = PlatformHelper.getInstance().getConfigDir().resolve(fileName);
        config = CommentedFileConfig.builder(path).build();
        try
        {
            config.load();
        }
        catch(Exception e)
        {
            iChunUtil.LOGGER.error("Error loading config {}, regenerating with defaults", fileName, e);
        }

        Field[] fields = this.getClass().getDeclaredFields();
        String[] lastCat = new String[] { "" }; //an array so to pass on the object through multiple functions
        for(Field field : fields)
        {
            field.setAccessible(true);
            if(!Modifier.isTransient(field.getModifiers()) && isValidField(field))
            {
                createWrapper(field, lastCat);
            }
        }

        config.save();

        onConfigLoaded();

        return (T)this;
    }

    private void createWrapper(Field field, String[] lastCat)
    {
        String category = "";
        if(field.isAnnotationPresent(CategoryDivider.class))
        {
            CategoryDivider divider = field.getAnnotation(CategoryDivider.class);
            if(divider.name().isEmpty())
            {
                throw new RuntimeException("WHY are you defining AN EMPTY CATEGORY?!");
            }
            lastCat[0] = divider.name();
        }
        category = lastCat[0];

        //get the default value
        Object defaultValue;
        try
        {
            defaultValue = field.get(this);
        }
        catch(IllegalAccessException e)
        {
            return;
        }

        String fieldName = field.getName();
        Class<?> clz = field.getType();
        String path = category.isEmpty() ? fieldName : category + "." + fieldName;

        Prop props; // should always exist
        if(field.isAnnotationPresent(Prop.class))
        {
            props = field.getAnnotation(Prop.class);
        }
        else
        {
            try
            {
                props = ConfigBase.class.getDeclaredField("CONFIGS").getAnnotation(Prop.class);
            }
            catch(NoSuchFieldException e)
            {
                throw new RuntimeException("CRITICAL: Failed to load default @Prop annotation from CONFIGS", e);
            }
        }

        String comment = resolveComment(props, fieldName);
        if(comment != null)
        {
            config.setComment(path, comment);
        }

        Object value;
        if(clz == int.class)
        {
            int min = props.min() == Double.MIN_VALUE ? Integer.MIN_VALUE : (int)props.min();
            int max = props.max() == Double.MAX_VALUE ? Integer.MAX_VALUE : (int)props.max();
            int loaded = config.contains(path) ? config.getInt(path) : (int)defaultValue;
            value = Math.min(max, Math.max(min, loaded));
        }
        else if(clz == double.class)
        {
            double loaded = config.contains(path) ? ((Number)config.get(path)).doubleValue() : (double)defaultValue;
            value = Math.min(props.max(), Math.max(props.min(), loaded));
        }
        else if(clz == boolean.class)
        {
            value = config.contains(path) ? (boolean)config.get(path) : (boolean)defaultValue;
        }
        else if(clz == String.class)
        {
            String loaded = config.contains(path) ? String.valueOf((Object)config.get(path)) : (String)defaultValue;
            if(!(props.values().length == 1 && props.values()[0].isEmpty()) && !Arrays.asList(props.values()).contains(loaded))
            {
                loaded = (String)defaultValue;
            }
            else if(!props.validator().equals("undefined") && !props.validator().isEmpty() && !runValidator(props.validator(), loaded))
            {
                loaded = (String)defaultValue;
            }
            value = loaded;
        }
        else if(clz.isEnum())
        {
            Enum<?> defaultEnum = (Enum<?>)defaultValue;
            if(config.contains(path))
            {
                value = parseEnum(clz, String.valueOf((Object)config.get(path)), defaultEnum);
            }
            else
            {
                value = defaultEnum;
            }
        }
        else if(defaultValue instanceof List)
        {
            List<?> loaded = config.contains(path) ? (List<?>)config.get(path) : (List<?>)defaultValue;
            List<String> asStrings = new ArrayList<>();
            for(Object o : loaded)
            {
                asStrings.add(String.valueOf(o));
            }
            if(!props.validator().equals("undefined") && !props.validator().isEmpty())
            {
                asStrings.removeIf(s -> !runValidator(props.validator(), s));
            }
            value = asStrings;
        }
        else
        {
            throw new RuntimeException("Unsupported config field type " + clz + " for " + fieldName);
        }

        try
        {
            field.set(this, value);
        }
        catch(IllegalAccessException e)
        {
            throw new RuntimeException(e);
        }

        config.set(path, value instanceof Enum ? ((Enum<?>)value).name() : value);

        HashSet<ValueWrapper<?>> vals = values.computeIfAbsent(category, v -> new HashSet<>());
        vals.add(new ValueWrapper<>(this, path, field));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Enum<?> parseEnum(Class<?> clz, String name, Enum<?> fallback)
    {
        try
        {
            return Enum.valueOf((Class<Enum>)clz, name);
        }
        catch(IllegalArgumentException e)
        {
            return fallback;
        }
    }

    private boolean runValidator(String methodName, Object candidate)
    {
        try
        {
            java.lang.reflect.Method method = this.getClass().getDeclaredMethod(methodName, Object.class);
            method.setAccessible(true);
            return (boolean)method.invoke(this, candidate);
        }
        catch(NoSuchMethodException e)
        {
            e.printStackTrace();
            return true;
        }
        catch(IllegalAccessException | InvocationTargetException e)
        {
            throw new RuntimeException("Can't find proper validator \"" + methodName + "\"");
        }
    }

    private @Nullable String resolveComment(Prop props, String fieldName)
    {
        if(!props.comment().equals("undefined"))
        {
            return props.comment();
        }

        try(InputStream in = this.getClass().getResourceAsStream("/assets/" + getModId() + "/lang/en_us.json"))
        {
            if(in == null)
            {
                return null;
            }
            Map<String, String> localization = (new Gson()).fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() {}.getType());

            String commentKey = "config." + getModId() + ".prop." + fieldName + ".desc";
            if(localization.containsKey(commentKey))
            {
                return localization.get(commentKey);
            }
        }
        catch(IOException e)
        {
            iChunUtil.LOGGER.warn("Error getting localization for config {} is not commented: {}", getConfigName(), fieldName);
        }

        if(PlatformHelper.getInstance().isDevelopmentEnvironment())
        {
            iChunUtil.LOGGER.warn("Property from {} is not commented: {}", getConfigName(), fieldName);
        }
        return null;
    }

    public abstract @Nonnull String getModId();
    public abstract @Nonnull String getConfigName();
    public @Nonnull ConfigType getConfigType()
    {
        return ConfigType.COMMON;
    }

    public void onPropertyChanged(String name, Field field, Object oldObj, Object newObj){}

    public void onConfigLoaded(){}

    public boolean hasInit()
    {
        return init;
    }

    public void save()
    {
        boolean changed = false;
        for(HashSet<ValueWrapper<?>> vals : values.values())
        {
            for(ValueWrapper<?> value : vals)
            {
                changed = value.save() || changed;
            }
        }
        if(changed)
        {
            config.save();
            onConfigLoaded();
        }
    }

    @Override
    public int compareTo(ConfigBase o)
    {
        if(getConfigName().equals(o.getConfigName()))
        {
            return 0;
        }
        return getConfigName().compareTo(o.getConfigName());
    }

    private static boolean isValidField(Field field)
    {
        return field.isAnnotationPresent(Prop.class) || field.getType() == int.class || field.getType() == double.class || field.getType() == boolean.class || field.getType() == String.class || field.getType().isEnum() || List.class.isAssignableFrom(field.getType());
    }

    public class ValueWrapper<T>
    {
        public final ConfigBase parent;
        private final @Nonnull String path;
        public final @Nonnull Field field;

        private Object lastObj;

        private ValueWrapper(ConfigBase config, String path, Field field)
        {
            this.parent = config;
            this.path = path;
            this.field = field;
            try
            {
                this.lastObj = field.get(parent);
            }
            catch(IllegalAccessException e)
            {
                this.lastObj = null;
            }
        }

        private boolean save() //returns true if the value has changed
        {
            try
            {
                field.setAccessible(true);
                Object o = field.get(parent);
                if(lastObj != null && !o.equals(lastObj))
                {
                    Object old = lastObj;
                    lastObj = o;
                    config.set(path, o instanceof Enum ? ((Enum<?>)o).name() : o);
                    parent.onPropertyChanged(field.getName(), field, old, lastObj);
                    return true;
                }
            }
            catch(IllegalAccessException e)
            {
                e.printStackTrace();
            }
            return false;
        }
    }

    public static enum FilterType
    {
        ALLOW,
        DENY
    }

    public static enum ConfigType
    {
        CLIENT,
        COMMON,
        SERVER
    }
}
