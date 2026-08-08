package com.chr.schedule.esb.xml;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TypeConverter {


    public static Map<String,Class> TypeMap = Arrays.stream(JavaType.values()).collect(Collectors.toMap(c->c.name(), c->c.getValue()));
    public static List<String> TypeList = Arrays.stream(JavaType.values()).map(c->c.name()).collect(Collectors.toList());
    // 字符串转整数，转换失败返回默认值

    public static Integer stringToInteger(String str, Integer defaultValue) {
        if (str == null || str.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // 字符串转浮点数，转换失败返回默认值
    public static Double stringToDouble(String str, Double defaultValue) {
        if (str == null || str.isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // 字符串转布尔值，转换失败返回默认值
    public static Boolean stringToBoolean(String str, Boolean defaultValue) {
        if (str == null) {
            return defaultValue;
        }
        String lowerStr = str.trim().toLowerCase();
        if ("true".equals(lowerStr) || "1".equals(lowerStr)) {
            return true;
        } else if ("false".equals(lowerStr) || "0".equals(lowerStr)) {
            return false;
        } else {
            return defaultValue;
        }
    }

    public static Float stringToFloat(String str, Float defaultValue) {
        if (str == null || str.isEmpty()) {
            return defaultValue;
        }
        try {
            return Float.parseFloat(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static Long stringToLong(String str, Long defaultValue) {
        if (str == null || str.isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static Short stringToShort(String str, Short defaultValue) {
        if (str == null || str.isEmpty()) {
            return defaultValue;
        }
        try {
            return Short.parseShort(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static Date stringToDate(String str) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
         return simpleDateFormat.parse(str);
    }

    // 整数转字符串
    public static String integerToString(Integer num) {
        return num == null ? null : num.toString();
    }

    // 浮点数转字符串
    public static String doubleToString(Double num) {
        return num == null ? null : num.toString();
    }

    // 布尔值转字符串
    public static String booleanToString(Boolean bool) {
        return bool == null ? null : bool.toString();
    }

    // 对象转字符串（处理null）
    public static String objectToString(Object obj) {
        return obj == null ? null : obj.toString();
    }

    // 通用转换方法：将对象转换为指定类型
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object value, Class<T> targetType, T defaultValue) {
        if (value == null) {
            return defaultValue;
        }

        if (targetType.isInstance(value)) {
            return (T) value;
        }

        try {
            if (targetType == String.class) {
                return (T) value.toString();
            } else if (targetType == Integer.class || targetType == int.class) {
                if (value instanceof Number) {
                    return (T) Integer.valueOf(((Number) value).intValue());
                } else if (value instanceof String) {
                    return (T) stringToInteger((String) value, (Integer) defaultValue);
                }
            } else if (targetType == Double.class || targetType == double.class) {
                if (value instanceof Number) {
                    return (T) Double.valueOf(((Number) value).doubleValue());
                } else if (value instanceof String) {
                    return (T) stringToDouble((String) value, (Double) defaultValue);
                }
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                if (value instanceof Boolean) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToBoolean((String) value, (Boolean) defaultValue);
                }
            }
            else if (targetType == Float.class || targetType == float.class) {
                if (value instanceof Float) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToFloat((String) value, (Float) defaultValue);
                }
            }
            else if (targetType == Long.class || targetType == long.class) {
                if (value instanceof Long) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToLong((String) value, (Long) defaultValue);
                }
            }
            else if (targetType == Short.class || targetType == short.class) {
                if (value instanceof Short) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToShort((String) value, (Short) defaultValue);
                }
            }

            else if (targetType == Date.class) {
                if (value instanceof Date) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToDate((String) value);
                }
            }
            // 可以扩展更多类型，如Long、Float等
        } catch (Exception e) {
        }

        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    public static <T> T convert(Object value, Class<T> targetType) {
        if (value == null) {
            return null;
        }

        if (targetType.isInstance(value)) {
            return (T) value;
        }

        try {
            if (targetType == String.class) {
                return (T) value.toString();
            } else if (targetType == Integer.class || targetType == int.class) {
                if (value instanceof Number) {
                    return (T) Integer.valueOf(((Number) value).intValue());
                } else if (value instanceof String) {
                    return (T) stringToInteger((String) value, 0);
                }
            } else if (targetType == Double.class || targetType == double.class) {
                if (value instanceof Number) {
                    return (T) Double.valueOf(((Number) value).doubleValue());
                } else if (value instanceof String) {
                    return (T) stringToDouble((String) value, 0.d);
                }
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                if (value instanceof Boolean) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToBoolean((String) value, false);
                }
            }
            else if (targetType == Float.class || targetType == float.class) {
                if (value instanceof Float) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToFloat((String) value, 0.f);
                }
            }
            else if (targetType == Long.class || targetType == long.class) {
                if (value instanceof Long) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToLong((String) value, 0l);
                }
            }
            else if (targetType == Short.class || targetType == short.class) {
                if (value instanceof Short) {

                    return (T) value;
                } else if (value instanceof String) {
                    Short d = 0;
                    return (T) stringToShort((String) value, d);
                }
            }
            else if (targetType == Date.class) {
                if (value instanceof Date) {
                    return (T) value;
                } else if (value instanceof String) {
                    return (T) stringToDate((String) value);
                }
            }
            // 可以扩展更多类型，如Long、Float等
        } catch (Exception e) {
        }

        return null;
    }
}
