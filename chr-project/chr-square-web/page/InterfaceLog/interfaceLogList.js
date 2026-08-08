layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;
    var laydate = layui.laydate;
    var d = new Date();
    var min = d.getMinutes()
    d.setMinutes(min - 10, 0, 0);
    laydate.render({
        elem: '#leftTime',
        value: d,
        type: 'datetime'
    });
    laydate.render({
        elem: '#rightTime',
        type: 'datetime'
    });

    var tableIns = table.render({
        elem: "#interfaceLogList",
        id: 'interfaceLogList',
        url:  common.fmsPath("/log/list"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data.data;
                return {
                    "count": res.data.total,
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                window.location.href = "/page/login/login.html";
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        where: {
            requestData: { leftTime :$(".leftTime").val()}
        },
        contentType: "application/json",
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        toolbar:true,
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        cols: [[
            {field:'index', title: '序号', width: 60, align: "center" , templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'code', title: '设备编码', width: 150,hide:true,  align: "center" },
            { field: 'type', title: '请求类型', width: 150, hide:true,  align: "center" },
            { field: 'createTime', title: '创建时间',width: 150, align: 'center' },
            { field: 'ip', title: '请求IP',width: 120,  align: "center" },
            { field: 'ticket', title: '发放令牌',hide:true,  align: 'center' },
            { field: 'interfaceName', title: '接口名称',hide:true,  align: 'center' },
            { field: 'bizCode', title: '业务代码',width: 200, align: 'left'  },
            { field: 'content', title: '资源内容', align: 'left'  },
            { field: 'createUser', title: '创建人', hide:true,align: 'center' }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , size : 'sm'
        , limits: [10, 15, 20]
        , limit:15 //每页默认显示的数量
    });


    

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var bizCode =$(".bizCode").val();
        var content =$(".content").val();
        var leftTime =$(".leftTime").val();
        var rightTime =$(".rightTime").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {bizCode:bizCode,content:content,leftTime:leftTime,rightTime:rightTime}
            }
        },'data')
    });

    $(".delAll_btn").click(function () {
        $("#fromId .layui-input").val("");
    })
    
})
