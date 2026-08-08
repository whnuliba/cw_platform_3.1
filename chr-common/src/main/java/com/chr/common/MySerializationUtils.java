package com.chr.common;

import org.apache.commons.lang3.SerializationUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Collectors;

public class MySerializationUtils {
    public static <E extends Serializable,T extends Serializable> E clone(T bean) {
        try {
            return (E) SerializationUtils.clone(bean);
        } catch (Exception ex) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static <E extends Serializable,T extends Serializable> E deepClone(T obj){
        E cloneObj = null;
        try {
            //写入字节流
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ObjectOutputStream obs = new ObjectOutputStream(out);
            obs.writeObject(obj);
            obs.close();

            //分配内存，写入原始对象，生成新对象
            ByteArrayInputStream ios = new ByteArrayInputStream(out.toByteArray());
            ObjectInputStream ois = new ObjectInputStream(ios);
            //返回生成的新对象
            cloneObj = (E) ois.readObject();
            ois.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return cloneObj;
    }

    public static <E, T> List<T> clone(List<E> input, Class<T> clazz) {
        List<T> output = new ArrayList<>();
        if (input != null && input.size() != 0) {
            try {
                for (E e : input) {
                    T t = clazz.newInstance();
                    Field [] mt =getAllFields(t.getClass());
                    List<Field> mtList = Arrays.asList(mt);
                    Map<String,Field> tMap =mtList.stream().collect(Collectors.toMap(Field::getName,c->c,(k1,k2)->k2));
                    Field[] fields =getAllFields(e.getClass());
                    for(Field f :fields){
                        f.setAccessible(true);
                        String fn =f.getName();
                        if(tMap.containsKey(fn) && !Modifier.isFinal(f.getModifiers())&& !Modifier.isStatic(f.getModifiers())&& !Modifier.isTransient(f.getModifiers())){
                            Object value = f.get(e);
                            Field tf =  tMap.get(fn);
                            tf.setAccessible(true);
                            tf.set(t,value);
                        }
                    }
                    output.add(t);
                }
            } catch (InstantiationException ex) {
                ex.printStackTrace();
            } catch (IllegalAccessException ex) {
                ex.printStackTrace();
            }
        }
        return output;
    }
    public static <E, T> void clone(List<E> input,List<T> output, Class<T> clazz) {
        if(output==null)
            throw new RuntimeException("输出列表不能空");
        if (input != null && input.size() != 0) {
            try {
                for (E e : input) {
                    T t = clazz.newInstance();
                    Field [] mt =getAllFields(t.getClass());
                    List<Field> mtList = Arrays.asList(mt);
                    Map<String,Field> tMap =mtList.stream().collect(Collectors.toMap(Field::getName,c->c));
                    Field[] fields =getAllFields(e.getClass());
                    for(Field f :fields){
                        f.setAccessible(true);
                        String fn =f.getName();
                        if(tMap.containsKey(fn) && !Modifier.isFinal(f.getModifiers())
                                && !Modifier.isStatic(f.getModifiers())
                                && !Modifier.isTransient(f.getModifiers())){
                            Object value = f.get(e);
                            Field tf =  tMap.get(fn);
                            tf.setAccessible(true);
                            tf.set(t,value);
                        }
                    }
                    output.add(t);
                }
            } catch (InstantiationException ex) {
                ex.printStackTrace();
            } catch (IllegalAccessException ex) {
                ex.printStackTrace();
            }
        }
    }
    private static Field[] getAllFields(Class<?> clazz) {
        List<Field> fieldList = new ArrayList<>();
        while (clazz != null){
            fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
            clazz = clazz.getSuperclass();
        }
        Field[] fields = new Field[fieldList.size()];
        return fieldList.toArray(fields);
    }


}
