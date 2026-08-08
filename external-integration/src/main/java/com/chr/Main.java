//package com.chr;
//
//import com.chr.jdbc.DbHandler;
//import com.chr.jdbc.DbUtil;
//import jdk.internal.org.objectweb.asm.ClassWriter;
//import jdk.internal.org.objectweb.asm.FieldVisitor;
//import jdk.internal.org.objectweb.asm.MethodVisitor;
//import jdk.internal.org.objectweb.asm.Opcodes;
//import org.springframework.expression.EvaluationContext;
//import org.springframework.expression.Expression;
//import org.springframework.expression.ExpressionParser;
//import org.springframework.expression.common.TemplateParserContext;
//import org.springframework.expression.spel.standard.SpelExpressionParser;
//import org.springframework.expression.spel.support.StandardEvaluationContext;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.lang.reflect.Field;
//import java.lang.reflect.InvocationTargetException;
//import java.lang.reflect.Method;
//import java.sql.*;
//import java.text.MessageFormat;
//import java.util.*;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
///**
// * ${NAME}
// * ${DATE} ${TIME}
// *
// * @author wanghao
// * @vrsion 1.0
// * ${PRODUCT_NAME}
// * ${PROJECT_NAME}
// */
//public class Main {
//
//    enum Test{
//        NORMAL("NORMAL","正常"),
//        COND("COND","条件"),
//        GROUP("GROUP","会签");
//
//        private String name;
//        private String value;
//
//        public String getName() {
//            return name;
//        }
//
//        public void setName(String name) {
//            this.name = name;
//        }
//
//        public String getValue() {
//            return value;
//        }
//
//        public void setValue(String value) {
//            this.value = value;
//        }
//
//        Test(String value,String name){
//            this.value = value;
//            this.name = name;
//        }
//
//    }
//
//    /**
//     * Mybati s 作为⼀个应⽤⼴泛的优秀的 ORM 开源框架，这个框架具有强⼤的灵活性，在四⼤组件
//     * (Executor 、 StatementHandler 、 ParameterHandler 、 ResultSetHandler) 处提供了简单易⽤的插 件扩展机制。Mybatis 对持久层的操作就是借助于四⼤核⼼对象。 MyBatis ⽀持⽤插件对四⼤核⼼对象进 ⾏拦截，对mybatis 来说插件就是拦截器，⽤来增强核⼼对象的功能，增强功能本质上是借助于底层的 动态代理实现的，换句话说，MyBatis 中的四⼤对象都是代理对象
//     * @param args
//     * @throws ClassNotFoundException
//     * @throws SQLException
//     */
//    public static void main(String[] args) throws ClassNotFoundException, SQLException {
//
//        ArrayList<String> list = new ArrayList<>();
//        String url="jdbc:oracle:thin:@10.3.200.220:1521:orcl";
//        String username = "cw_task";
//        String password="Aa123456";
//        String jdbcdriver="oracle.jdbc.driver.OracleDriver";
//        //    1、加载驱动
//        Class.forName(jdbcdriver);
//        //    2、建立连接
//        Connection conn = DriverManager.getConnection(url, username, password);
//        try {
//
//            DbHandler dbHandler = DbUtil.getDbHandler();
//            String [] srg = {"12"};
//            DatabaseMetaData metaData = conn.getMetaData();
//            System.out.println(metaData.getDatabaseProductName());
//            ResultSet resultSet = metaData.getCatalogs();
//            while (resultSet.next()) {
//                String string = resultSet.getString("TABLE_CAT");
//                list.add(string);
//            }
//
//
////            ResultSet tables = metaData.getTables(
////                    "BAK_MES_PROD",
////                    null,
////                    "%",
////                    new String[]{"TABLE", "VIEW"});
////            while (tables.next()) {
////                String name = tables.getString("TABLE_NAME");
////                list.add(name);
////            }
////            DatabaseMetaData metaData1 = conn.getMetaData();
////            ResultSet rs = metaData1.getColumns("BAK_MES_TASK", "sa", "CW_BASE_COMPONENT", "%");
////            while (rs.next()) {
////                Map<String,Object> json = new LinkedHashMap<>();
////                //  列明
////                json.put("columnName", rs.getString("COLUMN_NAME"));
////                //  列类型
////                json.put("typeName", rs.getString("TYPE_NAME"));
////                //  列备注
////                json.put("remarks", rs.getString("REMARKS"));
////                //list.add(json);
////            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        } finally {
//            conn.close();
//        }
//    }
//    public static void main1(String[] args) throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
//
//        //创建表达式解析器。
//        try {
//            //Main m = new Main();
//            //Field field = m.getClass().getDeclaredField("addr");
//            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
//            cw.visit(Opcodes.V1_8,Opcodes.ACC_PUBLIC,"com/chr/MainClass",null,"java/lang/Object",null);
//            //创建构造函数
//            MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
//            mv.visitCode();
//            mv.visitVarInsn(Opcodes.ALOAD, 0);
//            mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V");
//            mv.visitInsn(Opcodes.RETURN);
//            mv.visitMaxs(1, 1);
//            mv.visitEnd();
//
//            /**
//             * access：方法的访问权限，也就是public，private等
//             * name：  方法名
//             *         在Class中，有两个特殊方法名。<init>和<clinit>，其他的方法都是正常对应Java方法名。
//             *
//             *         <init>代表的是类的实例构造方法初始化，也就是new 一个类时，肯定会调用的方法。
//             *
//             *         <clinit>代表的类的初始化方法，不同于<init>，它不是显示调用的。因为Java虚拟机会自动调用<clinit>，并且保证在子类的<clinit>前调用父类的<clinit>。也就是说，Java虚拟机中，第一个被执行<clinit>方法的肯定是java.lang.Object。
//             *
//             *         注意：<init>和<clinit>执行的时机不一样，<clinit>的时机早于<init>，<clinit>是在类被加载阶段的初始化过程中调用<clinit>方法，而<init>方法的调用是在new一个类的实例的时候。
//             *
//             * descriptor：方法的描述符
//             *         所谓方法的描述符，就是字节码对代码中方法的形参和返回值的一个描述。其实就是一个一一对应的模板。如下：
//             *
//             *                    (IF)V =（表示方法的形参类型描述符)方法的返回值
//             * ———————————————
//             */
//            // 定义code方法
//            MethodVisitor methodVisitor = cw.visitMethod(Opcodes.ACC_PUBLIC, "code", "()V", null, null);
//            methodVisitor.visitCode();
//            methodVisitor.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
//            methodVisitor.visitLdcInsn("I'm a哈哈哈 Duck,Just Coding.....");
//            methodVisitor.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(Ljava/lang/String;)V");
//            methodVisitor.visitInsn(Opcodes.RETURN);
//            methodVisitor.visitMaxs(2, 2);
//            methodVisitor.visitEnd();
//
//
//
//            //access：变量的访问权限，，也就是public，private等
//           // name：变量名
//            //descriptor：变量的描述符，可以参考上面的Java类型对应的描述符
//            //signature：变量的签名，如果没有使用泛型则为null
//            //value：变量的初始值。这个字段仅作用于被final修饰的字段，或者接口中声明的变量。其他默认为null，变量的赋值是通过MethodVisitor 的 visitFieldInsn方法。
//            //FieldVisitor fv = cw.visitField(Opcodes.ACC_PUBLIC,"Name","java/lang/String",null,null);
//            FieldVisitor fv = cw.visitField(Opcodes.ACC_PUBLIC, "name", "Ljava/lang/String;", null, "wanghao");
//
//            fv.visitEnd();
//
//            cw.visitEnd();
//
//            byte [] bytes = cw.toByteArray();
//            File file = new File("D://temp/test.class");
//            FileOutputStream fout = new FileOutputStream(file);
//            fout.write(bytes);
//            fout.close();
//
//
//            Class<?>  customerClassLoader = new CustomerClassLoader().defineClass("com.chr.MainClass",bytes);
//            Object o = customerClassLoader.newInstance();
//            //FieldVisitor fv = cw.visitField(Opcodes.ACC_PUBLIC,"name","Ljava/lang/String",null,o);
//            //fv.visitEnd();
//
//            //Field dyF =
//
//
//            System.out.println(o.toString());
//
//            Map<String,Object> map = new HashMap<>();
//            Map<String,Object> map1 = new HashMap<>();
//            map1.put("name","wanghao");
//            map1.put("age",34);
//            map.put("student",map1);
//            ExpressionParser parser = new SpelExpressionParser();
//            //通过evaluationContext.setVariable可以在上下文中设定变量。
//            EvaluationContext context = new StandardEvaluationContext();
//            context .setVariable("bpm",map);
//            context .setVariable("orderNo","D");
//            String str = "#bpm[student][age]>22 && #bpm[student][age]>25";
//            String str1 = "#orderNo";
//
//            Expression expression = parser.parseExpression(str1);
//            Object obj = expression.getValue(context);
//            System.out.println(obj);
//        }catch (Exception ex){
//            throw new RuntimeException("el表达式错误"+ex.getMessage());
//        }
////        String rex = "^0O7[PMC]{1}[A-GZ]{1}[0-9A-Z]{2}[PEHRMT]{1}[0-9A-Z]{5}[1-9A-Z]{1}[1-9A-HL-NPR-TV-Y]{1}[1-9ABCD]{1}[1-9A-HL-NPR-TV-Y]{1}[A-Z0-9]{1}\\d{6}(RP|RM|RC)?$";
////       // String rex = "^abc(?>(RM|RP))?&";
////        String code = "0O7CE11P000001DAB4000175";
////        Pattern pattern = Pattern.compile(rex);
////        Matcher matcher = pattern.matcher(code);
////        System.out.println(matcher.find());
////        System.out.println("Hello world!");
//
////        //Test.values()
////        Method [] m = Test.class.getDeclaredMethods();
////        Method method =  Test.class.getDeclaredMethod("valueOf",String.class);
////        Object c =  method.invoke(null,"NORMAL");
////
////        // Object c =  method.getDefaultValue();
////        System.out.println(c.toString());
////        System.out.println(c.toString());
//
//
//
//
//    }
//}