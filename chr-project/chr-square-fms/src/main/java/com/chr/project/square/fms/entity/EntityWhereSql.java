package com.chr.project.square.fms.entity;

import java.lang.reflect.Field;

/**
 * @ProjectName: hotelNew
 * @Package: com.setup.hotel.entity
 * @ClassName: EntityWhereSql
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/13 13:38
 * @Version: 1.0
 */
public class EntityWhereSql {
    public static void main(String[] args) {
        String pojo = "InvPltProcTimeView";
        String pojoMin = pojo.replaceFirst(pojo, pojo.toLowerCase());
        Class<InvPltProcTimeView> aClass = InvPltProcTimeView.class;
        getService(pojo);
        System.out.println("*--*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*");
        getServiceImpl(pojo, pojoMin);
        System.out.println("*--*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*");
        getController(pojo, pojoMin);
        System.out.println("*--*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*-*");
        getWhereSql(aClass);

    }

    private static void getServiceImpl(String pojo, String pojoMin) {
        String serviceImpl = "@Service\n" +
                "public class " + pojo + "ServiceImpl  extends BaseServiceImpl<" + pojo + "Mapper, " + pojo + "> implements " + pojo + "Service {\n" +
                "\n" +
                "    @Autowired\n" +
                "    private " + pojo + "Mapper " + pojoMin + "Mapper;\n" +
                "\n" +
                "    @Override\n" +
                "    protected " + pojo + "Mapper mapper() {\n" +
                "        return " + pojoMin + "Mapper;\n" +
                "    }\n" +
                "\n" +
                "    @Override\n" +
                "    protected " + pojo + " defaultModel() {\n" +
                "        return new " + pojo + "();\n" +
                "    }\n" +
                "}";
        System.out.println(serviceImpl);
    }

    private static void getService(String pojo) {
        String service = "public interface " + pojo + "Service extends BaseService<" + pojo + "> {\n" +
                "}";
        System.out.println(service);
    }

    private static void getController(String pojo, String pojoMin) {

        String controller = "@RestController\n" +
                "@CrossOrigin\n" +
                "@RequestMapping(\"" + pojoMin + "\")\n" +
                "public class " + pojo + "Controller extends BaseController<" + pojo + "Service, " + pojo + "> {\n" +
                "\n" +
                "    @Autowired\n" +
                "    private " + pojo + "Service " + pojoMin + "Service;\n" +
                "\n" +
                "    @Override\n" +
                "    protected " + pojo + "Service service() {\n" +
                "        return " + pojoMin + "Service;\n" +
                "    }\n" +
                "}";
        System.out.println(controller);
    }

    private static void getWhereSql(Class<?> aClass) {

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("<sql id=\"whereSql\">\n" +
                "    <where>\n");
        Field[] fields = aClass.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            if (!field.getName().equals("serialVersionUID")) {
                if (field.getName().indexOf("id") != -1 || field.getName().indexOf("create_user") != -1) {
                    stringBuilder.append("  <if test=\"requestData." + field.getName() + " != null \"> and " + field.getName() + " = #{requestData." + field.getName() + "} </if>\n");
                } else {
                    if (field.getType().getName().equals("java.lang.String")) {
                        stringBuilder.append("  <if test=\'requestData." + field.getName() + " != null and requestData." + field.getName() + " != \"\"\'> and " + field.getName() + " like concat('%',#{requestData." + field.getName() + "},'%') </if>\n");
                    } else {
                        stringBuilder.append("  <if test=\"requestData." + field.getName() + " != null \"> and " + field.getName() + " = #{requestData." + field.getName() + "} </if>\n");
                    }
                }
            }
        }
        stringBuilder.append(" </where>\n" +
                "  </sql>");
        System.out.println(stringBuilder.toString());
    }


}
