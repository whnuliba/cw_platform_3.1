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
        elem: '#statTime',
        value: d,
        type: 'date'
    });

    var tableIns = table.render({
            elem: "#hisCapReportList",
            id: 'hisCapReportList',
            url:  common.fmsPath("/his-cap-report/list"),
            method: "post",
            parseData: function (res) {
                console.log(res)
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
                requestData: {}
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
                { field: 'processCode', title: '流程编码', minWidth: 100, align: "center" },
                { field: 'lineNo', title: '线体', minWidth: 150, align: "center" },
                { field: 'cellState', title: '电芯状态', align: 'center' },
                { field: 'cellType', title: '电芯类型', align: 'center' },
                { field: 'cellSum', title: '电芯数量', align: 'center'  },
                { field: 'grade', title: '等级', align: 'center'  },
                { field: 'statTime', title: '日期', align: 'center' }
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , page: true //是否显示分页
            , size : 'sm'
            , limits: [10, 15, 20]
            , limit:15 //每页默认显示的数量
        });

    $(".delAll_btn").click(function () {
        form.val('example',{
            lineNo:'',
            statTime:''
        })
    })


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var lineNo =$(".lineNo").val();
        var statTime =$(".statTime").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {lineNo:lineNo,statTime:statTime}
            }
        },'data')
    });
})
