package com.chr.common.exception;

import com.chr.common.CustomizeHttpServletRequestWrapper;
import com.chr.common.ErrorCode;
import com.chr.common.HttpContextUtils;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.ResponseStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理自定义的业务异常
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value = BussinessException.class)
    @ResponseBody
    public ResponseEntity<String> bizExceptionHandler(HttpServletRequest req, BussinessException e){
        logger.error("发生业务异常！原因是：{}",e);
        int code = ErrorCode.ERROR.code();
        if(e.errorCode!=0)
            code = e.errorCode;
        return new ResponseEntity<String>(code,ResponseStatus.ERROR,e.getErrorMsg());
    }
    /**
     * 处理空指针的异常
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value =NullPointerException.class)
    @ResponseBody
    public ResponseEntity<String>  exceptionHandler(HttpServletRequest req, NullPointerException e){
        logger.error("发生空指针异常！原因是:{}",e);
        return new ResponseEntity<String>(ErrorCode.ERROR_NULL.code(),ResponseStatus.ERROR,e.getMessage());
    }
    /**
     * 处理其他异常
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value =Exception.class)
    @ResponseBody
    public  ResponseEntity<String>  exceptionHandler(HttpServletRequest req, Exception e){
        logger.error("发生业务或程序逻辑异常！原因是:{}",e);
        CustomizeHttpServletRequestWrapper wrapper = new CustomizeHttpServletRequestWrapper(req);
       try{
           BufferedReader reader = wrapper.getReader();
           String bodyParams = reader.lines().collect(Collectors.joining());
           String ip = HttpContextUtils.getIpAddr(req);
           logger.error("IP 【{}】 ;RequestBody Parameters : {} ",ip, bodyParams);
       }catch (Exception exception){
           logger.error("读取参数流报错{}",exception);
       }
         // return handleExceptionInternal(ex, bodyParams, HttpHeaders.EMPTY, HttpStatus.NOT_FOUND, new ServletWebRequest(request));
        return new ResponseEntity<String>(ErrorCode.ERROR.code(),ResponseStatus.ERROR,e.getMessage());
    }

    /**
     * 权限不足
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value = AuthFailureException.class)
    @ResponseBody
    public ResponseEntity<String> bizExceptionHandler(HttpServletRequest req, AuthFailureException e){
        logger.error("发生业务异常！原因是：{}",e);
        return new ResponseEntity<String>(ErrorCode.AUTH_FAILED.code(),ResponseStatus.ERROR,e.errorMsg);
    }
}
