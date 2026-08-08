package com.chr.common;

import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * ClassName Request
 * Description
 * Create by 王浩
 * Date 2021/4/5 13:28
 */
@Data
public class Request<T> {
  private T data;
  public static boolean isRequest(Request r){
    if(r==null || r.getData()==null)
      return false;
    if(r.getData() instanceof List && ((List<?>) r.getData()).size()==0)
      return false;
    if(r.getData().getClass().getName().equals("java.lang.String") && !StringUtils.hasText(r.getData().toString().trim()))
      return false;
    return true;
  }

  public static <E> Request create(E e){
     Request<E> request = new Request<>();
      request.setData(e);
      return  request;
  }

}
