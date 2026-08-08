package com.chr.data.mongodb;

import com.chr.common.StringUtil;
import com.chr.common.utils.LogUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.lang.annotation.Annotation;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Service
public class MongodbClientServiceImpl implements MongodbClientService{
    @Autowired(required = false)
    private MongoTemplate mongoTemplate;
    static Criteria getCriteria(MdQuery mdQuery){
        String cond = mdQuery.getCond().trim().replace(" ","");
        switch (cond){
            case "lt":
                return Criteria.where(mdQuery.getField()).lt(mdQuery.getValue());
            case "gte":
                return   Criteria.where(mdQuery.getField()).gte(mdQuery.getValue());
            case "gt":
                return   Criteria.where(mdQuery.getField()).gt(mdQuery.getValue());
            case "lte":
                return   Criteria.where(mdQuery.getField()).lte(mdQuery.getValue());
            case "ne":
                return  Criteria.where(mdQuery.getField()).ne(mdQuery.getValue());
            case "in":
                return  Criteria.where(mdQuery.getField()).in(mdQuery.getValue());
            case "nin":
                return   Criteria.where(mdQuery.getField()).nin(mdQuery.getValue());
            default:
                return   Criteria.where(mdQuery.getField()).is(mdQuery.getValue());
        }
    }

    @Override
    public <E> MdPages query(MdPages<List<MdQuery>> pages, Class<E> clazz) {
         Annotation annotation = clazz.getAnnotation(Document.class);
         MdPages<E> page = new MdPages<>();
         page.setPageSize(pages.getPageSize());
         page.setCurrent(pages.getCurrent());
         page.setAsc(pages.isAsc());
         page.setField(pages.getField());
         page.setCollectionName(pages.getCollectionName());
         Query query = new Query();
         Criteria criteria = new Criteria();
         List<MdQuery> mdQueries = pages.getRequestData();
         List<Criteria> orlist = new ArrayList<>();
         List<Criteria> andlist = new ArrayList<>();
         mdQueries.forEach(item->{
             if(StringUtil.isNoneEmpty(item.getDataType())
                   && (MdDataType.DATE.equals(item.getDataType().toLowerCase())
                   ||MdDataType.DATE_TIME.equals(item.getDataType().toLowerCase())
                   ||MdDataType.DATE_TIME_RANGE.equals(item.getDataType().toLowerCase()))){
                 try {
                     SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                     if(item.getValue()!=null && StringUtil.isNoneEmpty(item.getValue().toString()))
                       item.setValue(dateFormat.parse(item.getValue().toString()));
                 }catch (Exception ex){
                     LogUtils.getInstance(this.getClass()).error("数据类型解析错误");
                     item.setValue(null);
                 }

             }
            if(StringUtil.isNoneEmpty(item.getField())){
                if(StringUtil.isNoneEmpty(item.getRegex())){
                    if(item.getLogic()!=null && "OR".equals(item.getLogic())){
                        orlist.add(Criteria.where(item.getField()).regex(item.getRegex()));
                    }else{
                        andlist.add(Criteria.where(item.getField()).regex(item.getRegex()));
                    }
                }else{
                    if(item.getLogic()!=null && "OR".equals(item.getLogic())){
                        if(StringUtil.isNoneEmpty(item.getCond())){
                            orlist.add(getCriteria(item));
                        }else
                           orlist.add(Criteria.where(item.getField()).is(item.getValue()));
                    }else{
                        if(StringUtil.isNoneEmpty(item.getCond())){
                            andlist.add(getCriteria(item));
                        }else
                           andlist.add(Criteria.where(item.getField()).is(item.getValue()));
                    }
                }
            }
        });

        if(orlist.size()>0){
            criteria.orOperator(orlist);
        }

        if(andlist.size()>0){
            criteria.andOperator(andlist);
        }
        // 查询总数
        query.addCriteria(criteria);
        if(annotation!=null){
            long count = mongoTemplate.count(query, clazz);
            if (count <= 0) {
                page.setTotal(0);
                page.setData(new ArrayList<>());
                return page;
            }
            if(pages.isAsc() && StringUtil.isNoneEmpty(pages.getField())){
                query = query.with(Sort.by(Sort.Order.asc(pages.getField())));
            }else{
                if(StringUtil.isNoneEmpty(pages.getField()))
                    query = query.with(Sort.by(Sort.Order.desc(pages.getField())));
            }
            query.skip(pages.getCurrent()* pages.getPageSize()).limit(pages.getPageSize());
            List<E> data = mongoTemplate.find(query, clazz);
            page.setTotal((int) count);
            page.setData(data);
            return page;
        }else{
            String collection = StringUtil.isNoneEmpty(page.getCollectionName())?page.getCollectionName():clazz.getSimpleName();
            long count = mongoTemplate.count(query, clazz,collection);
            if (count <= 0) {
                page.setTotal(0);
                page.setData(new ArrayList<>());
                return page;
            }
            if(pages.isAsc() && StringUtil.isNoneEmpty(pages.getField())){
                query = query.with(Sort.by(Sort.Order.asc(pages.getField())));
            }else{
                if(StringUtil.isNoneEmpty(pages.getField()))
                    query = query.with(Sort.by(Sort.Order.desc(pages.getField())));
            }
            query.skip(pages.getCurrent()* pages.getPageSize()).limit(pages.getPageSize());
            List<E> data = mongoTemplate.find(query, clazz,collection);
            page.setTotal((int) count);
            page.setData(data);
            return page;
        }

    }

    @Override
    public <E> MdPages query(MdPages<E> pages, Class<E> clazz, Function<E,List<MdQuery>> function) {
        E e = pages.getRequestData();
        MdPages mdPages = new MdPages();
        mdPages.setAsc(pages.isAsc());
        mdPages.setField(pages.getField());
        mdPages.setCurrent(pages.getCurrent());
        mdPages.setRequestData(function.apply(e));
        mdPages.setPageSize(pages.getPageSize());
        mdPages.setCollectionName(pages.getCollectionName());
        mdPages.setTotal(pages.getTotal());
        return query(mdPages,clazz);
    }

    @Override
    public <T> void save(T data, Class<T> clazz) {
        Annotation annotation = clazz.getAnnotation(Document.class);
        if(annotation!=null){
            mongoTemplate.save(data);
        }else
        {
            mongoTemplate.save(data,clazz.getSimpleName());
        }
    }

    @Override
    public <T> void save(T data, Class<T> clazz, String collection) {
        mongoTemplate.save(data,collection);
    }

    @Override
    public <E> List<E> find(MyQuery query,MyCriteria criteria, Class<E> clazz) {
        Annotation annotation = clazz.getAnnotation(Document.class);
        query.addCriteria(criteria);
        if(annotation!=null){
            return mongoTemplate.find(query,clazz);
        }
        return mongoTemplate.find(query,clazz,clazz.getSimpleName());
    }

    @Override
    public <E> List<E> find(MyQuery query, MyCriteria criteria, Class<E> clazz, String collection) {
        query.addCriteria(criteria);
        return mongoTemplate.find(query,clazz,collection);
    }

    @Override
    public <E> E findById(Object id, Class<E> clazz) {
        Annotation annotation = clazz.getAnnotation(Document.class);
        if(annotation!=null){
           return mongoTemplate.findById(id,clazz);
        }
        return mongoTemplate.findById(id,clazz,clazz.getSimpleName());
    }

    @Override
    public <E> E findById(Object id, Class<E> clazz, String collectionName) {
        return mongoTemplate.findById(id,clazz,collectionName);
    }

    @Override
    public <E> void removeById(Object id, Class<E> clazz) {
        Query query = new Query(Criteria.where("_id").is(id));
        Annotation annotation = clazz.getAnnotation(Document.class);
        if(annotation!=null){
             mongoTemplate.remove(query,clazz);
        }
         mongoTemplate.remove(query,clazz,clazz.getSimpleName());
    }

    @Override
    public void remove(Object object) {
        mongoTemplate.remove(object);
    }

    @Override
    public <E> void removeById(Object id, Class<E> clazz, String collectionName) {
        Query query = new Query(Criteria.where("_id").is(id));
        mongoTemplate.remove(query,clazz,collectionName);
    }

    @Override
    public <E> void updateById(Object id, MyUpdate update, Class<E> clazz) {
        Query query = new Query(Criteria.where("_id").is(id));
        Annotation annotation = clazz.getAnnotation(Document.class);
        Update _update = new Update();
        if(annotation!=null){
            mongoTemplate.updateFirst(query,update,clazz);
        }
        mongoTemplate.updateFirst(query,update,clazz,clazz.getSimpleName());
    }

    @Override
    public <E> void updateById(Object id,MyUpdate update, Class<E> clazz, String collectionName) {
        Query query = new Query(Criteria.where("_id").is(id));
        mongoTemplate.updateFirst(query,update,clazz,collectionName);
    }

    @Override
    public MongoTemplate getMongoTemplate() {
        return mongoTemplate;
    }
}
