layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        laydate=layui.laydate,
        table = layui.table;
    var d = new Date();
    var min = d.getMinutes()
    //d.setMinutes(min - 10, 0, 0);
    laydate.render({
        elem: '#bTime',
        value: d,
        type: 'date'
    });
    //d.setMinutes(min + 10, 0, 0);
    laydate.render({
        elem: '#eTime',
        type: 'date',
        value: new Date()
    });
    var lineInfo = [];
    httputil.post({
        url:common.fmsPath("/line/guest/all")
    },function(data){
        lineInfo = data;
        $(data).each(function(i,da){
            $(".lineId").append("<option value='"+da.id+"'>"+da.lineNo+"</option>>")
        });
        form.render('select' );
    });
    var cellStates = [];
    httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
        cellStates = data;
    });
    var initTable = false;
    var tableIns = table.render({
        elem: "#dailyEfficiencyStatisticsList",
        // url:  common.fmsPath("/process/list"),
        method: "post",
        parseData: function (res) {

            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data.data;
                return {
                    "count":res.data.total,
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                common.reloadLoginPage();
            }else{
                layer.alert("请求失败"+res.data,{ icon: 6 });
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        loading:false,
        contentType: "application/json",
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        toolbar:true,
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        cols: [[
            {field:'index', title: '序号', width: 80, templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'lineNo', title: '线体',  align: "center",templet:function(data){
                    for (let i = 0; i < lineInfo.length; i++) {
                        if(lineInfo[i]['id'] === data['lineNo']){
                            return lineInfo[i]['lineNo'];
                        }
                    }
                    return data['lineNo'];
                } },

            { field: 'deviceNo', title: '设备号', align: 'center' },
            { field: 'processCode', title: '工序编码', align: 'center' },
            { field: 'day', title: '日期(Day)', align: 'center' },
            { field: 'status', title: '时间(Hour)', align: 'center' },
            { field: 'increase', title: '数量', align: 'center' },
            {field: 'cellState', width: 200,title: '电芯状态', align: 'center', templet: function (d) {
                    var a = common.parseValue(cellStates, d.cellState);
                    if (a) return a.name;
                    return d;
                }
            },
        ]]
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size: 'sm'
        , limit:15 //每页默认显示的数量
        ,done:function(){
            soulTable.render(this);
        }
    });

    tableIns.reload();
    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var lineId =$(".lineId").val();
        var bTime =$(".bTime").val();
        var eTime =$(".eTime").val();
        var deviceNo =$(".deviceNo").val();

        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {lineNo:lineId,bTime:bTime,eTime:eTime,deviceNo:deviceNo}
            },
            url: common.fmsPath("/report/guest/daily_efficiency_statistics")
        },'data')
    });

    //批量删除
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
        $(".lineId option:first").prop("selected",'selected');
    })

})
