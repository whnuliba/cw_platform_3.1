package com.chr.data.mongodb;


import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.List;
import java.util.function.Function;


public interface MongodbClientService {

    <E> MdPages query(MdPages<List<MdQuery>> pages, Class<E> clazz);
    <E> MdPages query(MdPages<E> pages, Class<E> clazz, Function<E,List<MdQuery>> function);
    <T> void save(T data, Class<T> clazz);
    <T> void save(T data, Class<T> clazz,String collection);
     <E> List<E> find(MyQuery query,MyCriteria criteria, Class<E> clazz);
    <E> List<E> find(MyQuery query,MyCriteria criteria, Class<E> clazz,String collection);
    <E> E findById(Object id, Class<E> clazz);
    <E> E findById(Object id, Class<E> clazz,String collectionName);

    <E> void removeById(Object id, Class<E> clazz);
     void remove(Object object);
    <E> void removeById(Object id, Class<E> clazz,String collectionName);


    <E> void updateById(Object id,MyUpdate update, Class<E> clazz);
    <E> void updateById(Object id,MyUpdate update, Class<E> clazz,String collectionName);
    MongoTemplate getMongoTemplate();

}
