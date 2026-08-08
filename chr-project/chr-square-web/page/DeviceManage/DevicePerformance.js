layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable','laydate'], function ()
{
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;
    var laydate = layui.laydate;
    //执行laydate实例
    var d = new Date();
    var min = d.getMinutes()
    d.setMinutes(min-10,0,0);
    laydate.render({
        elem: '#bTime',
        value:d,
        type:'datetime'
    });
    laydate.render({
        elem: '#eTime',
        type:'datetime'
    });
    var tableIns = table.render({
        elem: "#devicePerformanceList",
        id:'devicePerformanceList',
        url:  common.fmsPath("/deviceperformance/getdeviceperformance"),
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
                common.reloadLoginPage();
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        where:getWhere(),
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        cols: [[
            {field:'index', title: '序号', width: 80, templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'startTime', title: '开始时间', align: 'center' ,width:200},
            { field: 'stopTime', title: '结束时间', align: 'center' ,width:200},
            { field: 'deviceNo', title: '设备编码', align: 'center' ,width:200},

            { field: 'CP', title: '制程精密度', align: 'center' ,width:200,hide:true},
            { field: 'CPK', title: '制程能力', align: 'center' ,width:200},
            { field: 'CA', title: '制程准确度', align: 'center' ,width:200,hide:true},
            { field: 'MTBF', title: 'MTBF', align: 'center' ,width:200},
            { field: 'MTTR', title: 'MTTR', align: 'center' ,width:200},
            { field: 'sigma', title: '西格玛', align: 'center' ,width:200,hide:true},
            { field: 'sixSigma', title: '六西格玛', align: 'center',width:200 ,hide:true},
            { field: 'UCL', title: 'UCL', align: 'center' ,width:200,hide:true},
            { field: 'LCL', title: 'LCL', align: 'center' ,width:200,hide:true},
            { field: 'USL', title: 'USL', align: 'center' ,width:200,hide:true},
            { field: 'LSL', title: 'LSL', align: 'center' ,width:200,hide:true},
            { field: 'OEE', title: 'OEE', align: 'center' ,width:200 },
            { field: 'OEE1', title: '性能率', align: 'center' ,width:200},
            { field: 'OEE2', title: '稼动率', align: 'center' ,width:200},
            { field: 'OEE3', title: '合格率', align: 'center' ,width:200},
            { field: 'OPE', title: '综合厂房绩效', align: 'center' ,width:200,hide:true},
            { field: 'OPE1', title: '厂房性能率', align: 'center',width:200 ,hide:true},
            { field: 'OPE2', title: '厂房利用率', align: 'center',width:200 ,hide:true},
            { field: 'OPE3', title: '厂房合格率', align: 'center',width:200 ,hide:true},
            { field: 'plant', title: '厂房编码', align: 'center' ,width:200},
            { field: 'lineNo', title: '线体', align: 'center' ,width:200},
            { field: 'statisticalTime', title: '统计时长', align: 'center' ,width:200},

        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit:15 //每页默认显示的数量
        ,done:function(){
            soulTable.render(this);
        }
    });
    function getWhere(){
        var deviceNo =$(".deviceNo").val();
        var data =
            {
                requestData: {
                    deviceNo:deviceNo,
                }
            }
        return data;
    }
    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where:getWhere()
        },'data')
    });
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
    })
})