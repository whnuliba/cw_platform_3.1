package com.chr.common.exception;

import lombok.Data;

/**
 * I18NException
 * 2022/11/1 12:41
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 * Accept-Language: zh-cn,zh;q=0.5
 *
 * 　　意思：浏览器支持的语言分别是简体中文和中文，优先支持简体中文。
 *
 * 　　详解：
 *
 * 　　Accept-Language表示浏览器所支持的语言类型；
 *
 * 　　zh-cn表示简体中文；zh 表示中文；
 *
 * 　   q是权重系数，范围 0 =< q <= 1，q 值越大，请求越倾向于获得其“;”之前的类型表示的内容，若没有指定 q 值，则默认为1，若被赋值为0，则用于提醒服务器哪些是浏览器不接受的内容类型。　
 *
 * 语法
 * Accept-Language: <language>
 * Accept-Language: <locale>
 * Accept-Language: *
 *
 * // Multiple types, weighted with the quality value syntax:
 * Accept-Language: fr-CH, fr;q=0.9, en;q=0.8, de;q=0.7, *;q=0.5
 * 指令
 * <language>
 *
 * 用含有两到三个字符的字符串表示的语言码。
 *
 * <locale>
 *
 * 完整的语言标签。除了语言本身之外，还会包含其他方面的信息，显示在中划线（"-"）后面。最常见的额外信息是国家或地区变种（如"en-US"）或者表示所用的字母系统（如"sr-Lat"）。其他变种诸如拼字法（"de-DE-1996"）等通常不被应用在这种场合。
 *
 * *
 *
 * 任意语言；"*"表示通配符。
 *
 * ;q= (q-factor weighting)紧跟在所标识语言的后面
 *
 * 值代表优先顺序，用相对质量价值 表示，又称为权重。q是权重系数，范围 0 =< q <= 1，q 值越大，请求越倾向于获得其“;”之前的类型表示的内容，若没有指定 q 值，则默认为1，若被赋值为0，则用于提醒服务器哪些是浏览器不接受的内容类型。
 *
 * 多个参数项用逗号隔开。
 *
 * af
 * 南非公用荷兰语
 *
 * sq
 * 阿尔巴尼亚语
 *
 * ar-sa
 * 阿拉伯语（沙特阿拉伯）
 *
 * ar-iq
 * 阿拉伯语（伊拉克）
 *
 * ar-eg
 * 阿拉伯语（埃及）
 *
 * ar-ly
 * 阿拉伯文（利比亚）
 *
 * ar-dz
 * 阿拉伯文（阿尔及利亚）
 *
 * ar-ma
 * 阿拉伯语（摩洛哥）
 *
 * ar-tn
 * 阿拉伯语（突尼斯）
 *
 * ar-om
 * 阿拉伯文（阿曼）
 *
 * ar-ye
 * 阿拉伯文（也门）
 *
 * ar-sy
 * 阿拉伯文（叙利亚）
 *
 * ar-jo
 * 阿拉伯文（约旦）
 *
 * ar-lb
 * 阿拉伯语（黎巴嫩）
 *
 * ar-kw
 * 阿拉伯文（科威特）
 *
 * ar-ae
 * 阿拉伯语（阿联酋）
 *
 * ar-bh
 * 阿拉伯语（巴林）
 *
 * ar-qa
 * 阿拉伯文（卡塔尔）
 *
 * eu
 * 巴斯克语
 *
 * bg
 * 保加利亚语
 *
 * be
 * 白俄罗斯语
 *
 * ca
 * 加泰罗尼亚语
 *
 * zh-tw
 * 中文（台湾）
 *
 * zh-cn
 * 中文（中华人民共和国）
 *
 * zh-hk
 * 中文（香港特区）
 *
 * zh-sg
 * 中文（新加坡）
 *
 * hr
 * 克罗地亚语
 *
 * cs
 * 捷克语
 *
 * da
 * 丹麦语
 *
 * nl
 * 荷兰语（标准）
 *
 * nl-be
 * 荷兰语（比利时）
 *
 * en
 * 英语
 *
 * en-us
 * 英语（美国）
 *
 * en-gb
 * 英语（英国）
 *
 * en-au
 * 英语（澳大利亚）
 *
 * en-ca
 * 英语（加拿大）
 *
 * en-nz
 * 英语（新西兰）
 *
 * en-ie
 * 英国（爱尔兰）
 *
 * en-za
 * 英语（南非）
 *
 * en-jm
 * 英语（牙买加）
 *
 * en
 * 英语（加勒比海）
 *
 * en-bz
 * 英语（伯利兹）
 *
 * en-tt
 * 英语（特立尼达和多巴哥）
 *
 * et
 * 爱沙尼亚语
 *
 * fo
 * 法罗语
 *
 * fa
 * 波斯语
 *
 * fi
 * 芬兰语
 *
 * fr
 * 法语（标准）
 *
 * fr-be
 * 法语（比利时）
 *
 * fr-ca
 * 法语（加拿大）
 *
 * fr-ch
 * 法语（瑞士）
 *
 * fr-lu
 * 法语（卢森堡）
 *
 * gd
 * 盖尔语（苏格兰）
 *
 * ga
 * 爱尔兰语
 *
 * de
 * 德语（标准）
 *
 * de-ch
 * 德语（瑞士）
 *
 * de-at
 * 德语（奥地利）
 *
 * de-lu
 * 德语（卢森堡）
 *
 * de-li
 * 德语（列支敦士登）
 *
 * el
 * 希腊
 *
 * he
 * 希伯来语
 *
 * hi
 * 印地文
 *
 * hu
 * 匈牙利语
 *
 * is
 * 冰岛语
 *
 * id
 * 印度尼西亚语
 *
 * it
 * 意大利语（标准）
 *
 * it-ch
 * 意大利语（瑞士）
 *
 * ja
 * 日语
 *
 * ko
 * 韩语
 *
 * ko
 * 韩文（韓文）
 *
 * lv
 * 拉脱维亚语
 *
 * lt
 * 立陶宛语
 *
 * mk
 * 马其顿语（前南马其顿）
 *
 * ms
 * 马来西亚语
 *
 * mt
 * 马耳他语
 *
 * no
 * 挪威文（巴克摩）
 *
 * no
 * 挪威文（耐诺斯克）
 *
 * pl
 * 波兰语
 *
 * pt-br
 * 葡萄牙语（巴西）
 *
 * pt
 * 葡萄牙语（葡萄牙）
 *
 * rm
 * 里托罗曼斯文
 *
 * ro
 * 罗马尼亚语
 *
 * ro-mo
 * 罗马尼亚语（摩尔多瓦共和国）
 *
 * ru
 * 俄语
 *
 * ru-mo
 * 俄罗斯（摩尔多瓦共和国）
 *
 * sz
 * 萨米语（拉普语）
 *
 * sr
 * 塞尔维亚语（西里尔文）
 *
 * sr
 * 塞尔维亚语（拉丁）
 *
 * sk
 * 斯洛伐克语
 *
 * sl
 * 斯洛文尼亚语
 *
 * sb
 * 索布语
 *
 * es
 * 西班牙语（西班牙）
 *
 * es-mx
 * 西班牙语（墨西哥）
 *
 * es-gt
 * 西班牙语（危地马拉）
 *
 * es-cr
 * 西班牙语（哥​​斯达黎加）
 *
 * es-pa
 * 西班牙语（巴拿马）
 *
 * es-do
 * 西班牙文（多米尼加共和国）
 *
 * es-ve
 * 西班牙语（委内瑞拉）
 *
 * es-co
 * 西班牙语（哥​​伦比亚）
 *
 * es-pe
 * 西班牙语（秘鲁）
 *
 * es-ar
 * 西班牙语（阿根廷）
 *
 * es-ec
 * 西班牙语（厄瓜多尔）
 *
 * es-cl
 * 西班牙语（智利）
 *
 * es-uy
 * 西班牙语（乌拉圭）
 *
 * es-py
 * 西班牙语（巴拉圭）
 *
 * es-bo
 * 西班牙语（玻利维亚）
 *
 * es-sv
 * 西班牙语（萨尔瓦多）
 *
 * es-hn
 * 西班牙语（洪都拉斯）
 *
 * es-ni
 * 西班牙语（尼加拉瓜）
 *
 * es-pr
 * 西班牙语（波多黎各）
 *
 * sx
 * 苏图语
 *
 * sv
 * 瑞典语
 *
 * sv-fi
 * 瑞典语（芬兰）
 *
 * th
 * 泰国语
 *
 * ts
 * 特松加语
 *
 * tn
 * 茨瓦纳语
 *
 * tr
 * 土耳其语
 *
 * uk
 * 乌克兰语
 *
 * ur
 * 乌尔都语
 *
 * ve
 * 文达语
 *
 * vi
 * 越南语
 *
 * xh
 * 科萨语
 *
 * ji
 * 意第绪语
 *
 * zu
 * 祖鲁语
 */
@Data
public class I18NExceptionEntity{
    private String ch;
    private String zh;
    private String en;
    /**
     * 越南
     */
    private String vn;
    /**
     * 德国
     */
    private String ger;
    /**
     * 日本
     */
    private String japan;
    /**
     * 法国
     */
    private String fre;
    /**
     * 异常编码
     */
    private String exceptionCode;
    /**
     * 波兰
     */
    private String poland;
    /**
     * 韩国
     */
    private String korea;
    private String ln1;
    private String ln2;
    private String ln3;
}
