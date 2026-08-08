package com.chr;

import com.chr.common.MyObjectUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.AuthFailureException;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.RsaUtil;
import com.chr.core.key.UKey;
import com.chr.core.key.UKeyConstant;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author: wanghao
 * @Description: Main
 * @Date: Create in 16:08 2024/7/22
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class UkMain {
    public static void main(String[] args) {
      String key = "WmKwGCy0NBFTdnMWHfJwI32kD5QPbnHDF1ubGC+sERqybCebBYG8jgS91QasTKYmMhZMRqT93YzF3lG848fOp5cFCL0uVTFupeunTFWT8rc1l+j+2Qzd8tq3MRN+to8XlO/u85oBQDiOZs6e+61e4z4mthUM5mAvH05FzSVslXU=";
        try{
            String str = createKey("LANJING_FMS","2025-03-01 00:00:00","2025-10-01 00:00:00",0);
            checkUKey("LANJING_FMS",str);
        }catch (Exception ex){
            System.out.println(ex.getMessage());
        }
    }

    /**
     *
     * @param app
     * @param initDate 初始日期，最多能回退到的日期
     * @param expireDate 有效日期
     * @param model 模式 0 需要判定 1 永久开放
     * @return
     */
    private static String  createKey(String app,String initDate,String expireDate,int model){
        RsaUtil rsaUtil = new RsaUtil();
        try {
            UKey uKey = new UKey();
            uKey.setMode(model);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            uKey.setInitDate(simpleDateFormat.parse(initDate));
            uKey.setExpireDate(simpleDateFormat.parse(expireDate));
            uKey.setProject(app);
            String secret = MyObjectUtils.serialize(uKey);
            String str = rsaUtil.Encrypt(secret, UKeyConstant.publicKey);
            System.out.println(str);


            //获取证书
            String lp = "D://temp"+File.separator+"licence_lanjing_1001";
            if(!StringUtil.isNoneEmpty(lp)){
                String os = System.getProperty("os.name");
                //Windows操作系统
                String separator = File.separator;
                if (os != null && os.toLowerCase().startsWith("win")) {
                    lp = "C:\\Windows"+separator+"licence";
                } else if (os != null && os.toLowerCase().startsWith("linux")) {//Linux操作系统
                    lp = "/etc"+separator+"licence";
                } else { //其它操作系统
                    lp = "/etc"+separator+"licence";
                }
            }
            StringBuilder licenceStr = new StringBuilder();
            //StringReader reader = new StringReader(lp);
            FileOutputStream fin = null;
            OutputStreamWriter reader = null;
            BufferedWriter buffReader = null;
            try {
                fin = new FileOutputStream(lp);
                reader = new OutputStreamWriter(fin);
                buffReader = new BufferedWriter(reader);
                buffReader.write(str);
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }finally {
                try {
                    if(buffReader!=null)
                        buffReader.close();
                    if(reader!=null)
                        reader.close();
                    if(fin!=null)
                        fin.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            return str;
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }
    }

    private static void checkUKey(String appCode,String addSecret){
        //获取redis的可以信息
        if(appCode==null || !StringUtil.isNoneEmpty(appCode.toString()))
        {
            throw new AuthFailureException("未配置系统参数编码");
        }
        //获取证书
        String lp ="";// "D://temp"+File.separator+"licence";
        if(!StringUtil.isNoneEmpty(lp)){
            String os = System.getProperty("os.name");
            //Windows操作系统
            String separator = File.separator;
            if (os != null && os.toLowerCase().startsWith("win")) {
                lp = "C:\\Windows"+separator+"licence";
            } else if (os != null && os.toLowerCase().startsWith("linux")) {//Linux操作系统
                lp = "/etc"+separator+"licence";
            } else { //其它操作系统
                lp = "/etc"+separator+"licence";
            }
        }
        StringBuilder licenceStr = new StringBuilder();
        //StringReader reader = new StringReader(lp);
        FileInputStream fin = null;
        InputStreamReader reader = null;
        BufferedReader buffReader = null;
        try {
            fin = new FileInputStream(lp);
            reader = new InputStreamReader(fin);
            buffReader = new BufferedReader(reader);

            String strTmp = "";
            while((strTmp = buffReader.readLine())!=null){
                licenceStr.append(strTmp);
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            try {
                if(buffReader!=null)
                    buffReader.close();
                if(reader!=null)
                    reader.close();
                if(fin!=null)
                    fin.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        //获取APP编码
        try {
            RsaUtil rsaUtil = new RsaUtil();
            String str =rsaUtil.Decrypt(licenceStr.toString(), UKeyConstant.privateKey);
            UKey uKey = MyObjectUtils.deserialize(str, UKey.class);
            if(uKey.getMode()==1)
                return;
            if(uKey.getInitDate() ==null)
                throw new BussinessException(502,"uk初始时间不明确");
            String code = uKey.getProject();
            if(!StringUtil.isNoneEmpty(code)){
                throw new BussinessException(502,"项目编码不能为空");
            }
            if(!appCode.equals(code)){
                throw new BussinessException(502,"该UK不是当前项目的");
            }
            long ukTimestamp  =uKey.getInitDate().getTime();
            long currTimestamp = (new Date()).getTime();
            if((currTimestamp+(24*60*60*1000))<=ukTimestamp)
                throw new BussinessException(502,"uk时间不合法");
            if(uKey.getExpireDate() ==null)
                return;
            long ukExpire = uKey.getExpireDate().getTime();
            if(currTimestamp > ukExpire)
                throw new BussinessException(502,"当前授权已经到期");
        } catch (Exception e) {
            throw new BussinessException(502,"uk不合法");
        }

    }
}
