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
    var lineInfo = [];
    httputil.post({
        url:common.fmsPath("/line/guest/all")
    },function(data){
        lineInfo = data;
        $(data).each(function(i,da){
            console.log(da)
            $(".lineNo").append("<option value='"+da.id+"'>"+da.lineNo+"</option>>")
        });
        form.render('select' );
    });
    var cellStates = [];
    httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
        cellStates = data;
        console.log(cellStates);
    });
    var tableIns = table.render({
        elem: "#chargeResultList",
        id:'chargeResultList',
        url:  common.fmsHisPath("/chargeresultfmshis/list"),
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
            } else if (res.code == 500) {
                layer.alert(res.data);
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
            { field: 'cellBarCode', title: '电芯条码', minWidth: 220  ,  align: 'center' },
            { field: 'lotNo', title: '电芯批次', minWidth: 140, align: 'center' },
            { field: 'lineId', title: '线体', width: 145,  align: "center",templet:function(data){
                    for (let i = 0; i < lineInfo.length; i++) {
                        if(lineInfo[i]['id'] === data['lineId']){
                            return lineInfo[i]['lineNo'];
                        }
                    }
                    return data['lineNo'];
                } },
            { field: 'cellType', title: '电芯型号',minWidth: 100, align: 'center' },
            { field: 'pltCode', title: '托盘条码',minWidth: 200,  align: 'center' },
            { field: 'actId', title: '托盘激活Id',hide:true,  align: 'center' },
            { field: 'channelNo', title: '通道',minWidth: 100,  align: 'center' },
            {field: 'cellState', width: 150,title: '电芯状态', align: 'center', templet: function (d) {
                    var a = common.parseValue(cellStates, d.cellState);
                    if (a) return a.name;
                    return d;
                }
            },

            { field: 'inStation', title: '入站时间',  align: 'center'  ,width:200},
            { field: 'outStation', title: '出站时间',  align: 'center' ,width:200},

            { field: 'totalCapacity', title: '总容量',minWidth: 150,  align: 'right' },
            { field: 'beginVoltage', title: '初始电压',minWidth: 100,  align: 'right' },
            { field: 'endVoltage', title: '结束电压',minWidth: 150,  align: 'right' },
            { field: 'protectCode', title: '保护参数',minWidth: 150,  align: 'center' },
            { field: 'temperature', title: '温度', minWidth: 100, align: 'center' },
            { field: 'beginTime', title: '开始时间',  align: 'center' ,width:200},
            { field: 'endTime', title: '结束时间',  align: 'center' ,width:200},
            { field: 'flowCode', title: '化成流程',minWidth: 150,  align: 'center' },
            { field: 'boxCode', title: 'BOX',minWidth: 150,  align: 'center' },
            { field: 'unit', title: '单位',minWidth: 100,  align: 'center' },
            { field: 'workNo', title: '工单', minWidth: 150, align: 'center' },
            { field: 'remark', title: '备注', align: 'left', width:200},
            { field: 'errorCode', title: '错误代码', align: 'center', width:150},
            { field: 'flowVersion', title: '流程版本', align: 'center',width:200 },
            { field: 'processName', title: '工序名称',minWidth: 150,  align: 'center' },
            { field: 'workShift', title: '班次',minWidth: 100,  align: 'center' },
            { field: 'workPeople', title: '人员',minWidth: 100,   align: 'center' },
            { field: 'deviceNo', title: '设备号', align: 'center' ,width:200},
            { field: 'deviceState', title: '设备状态',hide:false,minWidth:150,  align: 'center' },
            { field: 'lineId', title: '线体Id',hide:true,  align: 'center' },
            { title: '操作', minWidth: 175, templet: '#chargeResultListBar', fixed: "right", align: "center" }

        ]]
        // , skin: 'row' //表格风格
        , even: true
        , size: 'sm'
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit:15 //每页默认显示的数量
        ,done:function(){
            soulTable.render(this);
        }
    });
    function getWhere(){
        var lotNo =$(".lotNo").val();
        var cellType =$(".cellType").val();
        var workNo =$(".workNo").val();
        var pltCode =$(".pltCode").val();
        var cellBarCode =$(".cellBarCode").val();
        var cellState =$(".cellState").val();
        var bTime = $("#bTime").val();
        var eTime=$("#eTime").val();
        var lineId=$(".lineNo").val();
        var data =
            {
                requestData: {
                    lotNo:lotNo,
                    cellType:cellType,
                    workNo:workNo,
                    pltCode:pltCode,
                    cellBarCode:cellBarCode,
                    lineId:lineId,
                    cellState:cellState,
                    bTime:bTime,
                    eTime:eTime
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
        $(".lineNo option:first").prop("selected",'selected');
    })
    //流程明细
    function cellFlowDts(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:['1366px','768px'],
            title: "化成信息明细：托盘电芯【"+edit.pltCode+"；"+edit.cellBarCode+"】",
            type: 2,
            content: "ChargeResultDtsFmsHis.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".cellId").val(edit.id);
                    body.find(".cellBarCode").val(edit.cellBarCode);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        //layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }
    //列表操作
    table.on('tool(chargeResultList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'flow') { //编辑
            cellFlowDts(data);
        }
    });
})