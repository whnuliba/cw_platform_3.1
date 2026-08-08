//package com.chr.core.plugin;
//
//import com.chr.core.annotation.SaasService;
//import com.sun.source.util.TreePath;
//import com.sun.tools.javac.api.JavacTrees;
//import com.sun.tools.javac.model.JavacElements;
//import com.sun.tools.javac.processing.JavacProcessingEnvironment;
//import com.sun.tools.javac.tree.JCTree;
//import com.sun.tools.javac.tree.TreeMaker;
//import com.sun.tools.javac.tree.TreeTranslator;
//import com.sun.tools.javac.util.Context;
//import com.sun.tools.javac.util.List;
//import com.sun.tools.javac.util.Name;
//import com.sun.tools.javac.util.Names;
//
//import javax.annotation.processing.*;
//import javax.lang.model.SourceVersion;
//import javax.lang.model.element.Element;
//import javax.lang.model.element.TypeElement;
//import javax.lang.model.util.Elements;
//import java.util.Iterator;
//import java.util.Map;
//import java.util.Set;
//import java.util.concurrent.ConcurrentHashMap;
//
//@SupportedAnnotationTypes("com.chr.core.annotation.SaasService")
//@SupportedSourceVersion(SourceVersion.RELEASE_8)
//public class SaasServiceProcessor extends AbstractProcessor {
//
//    private static Map<String, String> tis = new ConcurrentHashMap<>();
//    private JavacTrees javacTrees;
//    private Elements elementsUtil;
//
//    private Names names;
//
//    private TreeMaker treeMakers;
//
//    private Messager messagers;
//
//    @Override
//    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
//        boolean thirdPresent = isPresent("com.xxl.job.core.handler.annotation.XxlJob");
//        // 判断方法应该添加什么注解
//        String pkg, clz;
//        if (thirdPresent) {
//            pkg = "com.xxl.job.core.handler.annotation";
//            clz = "XxlJob";
//        } else {
//            pkg = "org.springframework.scheduling.annotation";
//            clz = "Scheduled";
//        }
//        for (Element element : roundEnvironment.getElementsAnnotatedWith(SaasService.class)) {
//            javax.lang.model.element.Name methodName = element.getSimpleName();
//            TypeElement typeElem = (TypeElement) element.getEnclosingElement();
//            String typeName = typeElem.getQualifiedName().toString();
//            String list = tis.get(typeName);
//            if (null == list) {
//                JCTree.JCIdent jcIdent = treeMakers.Ident(names.fromString(pkg));
//                Name className = names.fromString(clz);
//                JCTree.JCFieldAccess jcFieldAccess = treeMakers.Select(jcIdent, className);
//                JCTree.JCImport anImport = treeMakers.Import(jcFieldAccess, false);
//                // 导入注解类
//                TreePath path = javacTrees.getPath(typeElem);
//                JCTree.JCCompilationUnit jccu = (JCTree.JCCompilationUnit) path.getCompilationUnit();
//                jccu.defs = jccu.defs.prepend(anImport);
//                tis.put(typeName, "Scheduled");
//            }
//            JCTree jcTree = javacTrees.getTree(typeElem);
//            jcTree.accept(new TreeTranslator() {
//                @Override
//                public void visitClassDef(JCTree.JCClassDecl jcClassDecl) {
//
//                    super.visitClassDef(jcClassDecl);
//                }
//
//                @Override
//                public void visitMethodDef(JCTree.JCMethodDecl methodDecl) {
//                    if (methodName.toString().equals(methodDecl.getName().toString())) {
//                        if (methodDecl.mods.annotations.toString().contains("Hello")) {
//                            List<JCTree.JCAnnotation> annotations = methodDecl.mods.annotations;
//                            List<JCTree.JCAnnotation> nil = List.nil();
//                            for (int i = 0; i < annotations.size(); i++) {
//                                JCTree.JCAnnotation anno = annotations.get(i);
//                                if ("CLZ".equals(anno.type.toString())) {
//                                    JCTree.JCAnnotation e;
//                                    if (thirdPresent) {
//                                        e = treeMakers.Annotation(treeMakers.Ident(names.fromString(clz)), // 注解名称
//                                                List.of(treeMakers.Exec(treeMakers.Assign(treeMakers.Ident(names.fromString("value")), // 注解属性
//                                                        treeMakers.Literal(methodName.toString()))).expr));// 注解属性值
//                                    } else {
//                                        e = treeMakers.Annotation(treeMakers.Ident(names.fromString(clz)), anno.args);
//                                    }
//                                    nil = nil.append(e);
//                                } else {
//                                    nil = nil.append(anno);
//                                }
//                            }
//                            // 修改方法注解
//                            methodDecl.mods.annotations = nil;
//                        }
//                    }
//                    super.visitMethodDef(methodDecl);
//                }
//            });
//        }
//        return false;
//    }
//
//    private static boolean isPresent(String name) {
//        try {
//            SaasServiceProcessor.class.getClassLoader().loadClass(name);
//            return true;
//        } catch (ClassNotFoundException e) {
//            return false;
//        }
//    }
//
///*
//    @Override
//    public boolean process(Set<? extends TypeElement> set, RoundEnvironment roundEnvironment) {
//        //Set<? extends Element> sets = roundEnvironment.getElementsAnnotatedWith(SaasService.class);
//        Context context = ((JavacProcessingEnvironment) this.processingEnv).getContext();
//        JavacElements elementUtils = (JavacElements) this.processingEnv.getElementUtils();
//        TreeMaker treeMaker = TreeMaker.instance(context);
//
//        JCTree.JCClassDecl jcClassDecl;
//        JCTree.JCMethodDecl jcMethodDecl;
//        for (Iterator ele = roundEnvironment.getElementsAnnotatedWith(SaasService.class).iterator();
//             ele.hasNext();
//             jcMethodDecl.body = treeMaker.Block(0L,
//                     List.of(treeMaker.Exec(treeMaker.Apply(List.nil(),
//                             treeMaker.Select(treeMaker.Select(treeMaker.Ident(elementUtils.getName("System")), elementUtils.getName("out")), elementUtils.getName("println")),
//                             List.of(treeMaker.Literal("这是HelloWorld打印的")))),
//                             jcMethodDecl.body))) {
//            Element element = (Element) ele.next();
//            jcMethodDecl = (JCTree.JCMethodDecl) elementUtils.getTree(element);
//            treeMaker.pos = jcMethodDecl.pos;
//        }
//        return false;
//    }
//*/
//
//    @Override
//    public synchronized void init(ProcessingEnvironment processingEnvironment) {
//        super.init(processingEnvironment);
//        this.javacTrees = JavacTrees.instance(processingEnvironment);
//        this.elementsUtil=processingEnvironment.getElementUtils();
//        Context context = ((JavacProcessingEnvironment)processingEnvironment).getContext();
//        this.names =Names.instance(context);
//        this.treeMakers =TreeMaker.instance(context);
//        this.messagers=processingEnvironment.getMessager();
//    }
//}
