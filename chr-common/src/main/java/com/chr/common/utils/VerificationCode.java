package com.chr.common.utils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class VerificationCode {
    protected BufferedImage image;//图像
    private String str;//验证码
    private  char code[];
    private static final String  CODE_INIT_STRING = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ123456789";
    private VerificationCode(String codeStr){
        this.code=codeStr.toCharArray();
        init();// 初始化属性
    }
    //取得RandomNumUtil实例
    public static VerificationCode Instance(){
        return new VerificationCode(CODE_INIT_STRING);
    }
    //取得验证码图片
    public BufferedImage getImage(){
        return this.image;
    }
    //取得图片的验证码
    public String getString(){
        return this.str;
    }

    private void init() {
        // 在内存中创建图象
        int width=110,height=36;
        BufferedImage image=new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g =image.createGraphics();
        Random random=new Random();
        g.setColor(getRandColor(240,255));
        //g.setColor(new Color(255,255,255));
        g.fillRect(0, 0, width, height);
        //g.setFont(new Font("Times New Roman", Font.PLAIN, 28));
        //g.setColor(getRandColor(160,200));
        int line = random.nextInt(25);
        for(int i=0;i<line;i++){
            int x=random.nextInt(width);
            int y=random.nextInt(height);
            int x1=random.nextInt(12);
            int y1=random.nextInt(12);
            //g.setStroke(new BasicStroke(2.0f));
            g.setColor(getRandColor(160,200));
            g.drawLine(0, y, width, random.nextInt(height));
        }

        int rote = random.nextInt(25);
        for(int i=0;i<rote;i++){
            //g.setStroke(new BasicStroke((int)Math.random()*4.0f));
            g.setColor(getRandColor(160,200));
            g.drawArc(0,random.nextInt(30),110,36,random.nextInt(60),random.nextInt(120));
        }
        //for(int i=0;i<25;i++){
            //g.drawArc(0,20,width,height,90,-180);
       // }
        String sRand="";
        for(int i=0;i<4;i++){
            String rand=String.valueOf(code[random.nextInt(code.length)]);
            sRand+=rand;
            g.setFont(getRandomFont());
            g.setColor(getRandColor(100,160));//new Color(20+random.nextInt(110),20+random.nextInt(110),20+random.nextInt(110)));
//            if(i==0){
//                g.translate(i*20+15, 20);
//                g.rotate(10*Math.PI/180);
//                g.drawString(rand, 0, 0);
//            }else{
//                g.drawString(rand, i*20+15, 28);
//            }
            g.drawString(rand, i*20+15, 28);
        }
        this.str=sRand;
        g.dispose();
        this.image=image;/* 赋值图像 */
    }
    public Color getRandColor(int fc,int bc){
        Random random=new Random();
        if(fc>255)
            fc=255;
        if(bc>255)
            bc=255;
        int r=fc+random.nextInt(bc-fc);
        int g=fc+random.nextInt(bc-fc);
        int b=fc+random.nextInt(bc-fc);
        return new Color(r,g,b);
    }
    public Font getRandomFont() {
        String[] fonts = {"Georgia", "Verdana", "Arial", "Tahoma", "Time News Roman", "Courier New", "Arial Black", "Quantzite"};
        int fontIndex = (int)Math.round(Math.random() * (fonts.length - 1));
        int fontSize = (int) Math.round(Math.random() * 10 + 15);
        return new Font(fonts[fontIndex], Font.PLAIN, fontSize);
    }
}
