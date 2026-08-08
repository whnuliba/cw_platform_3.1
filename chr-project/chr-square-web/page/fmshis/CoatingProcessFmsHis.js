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
    });
            var tableIns = table.render({
                elem: "#coatingProcessList",
                id:'coatingProcessList',
                url:  common.fmsHisPath("/coatingprocessfmshis/list"),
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
                    { field: 'cellBarCode', title: '电芯条码', align: 'center' ,width:220},
                    { field: 'lotNo', title: '电芯批次',  minWidth: 150,align: 'center' },
                    { field: 'lineId', title: '线体', width: 145,  align: "center",templet:function(data){
                            for (let i = 0; i < lineInfo.length; i++) {
                                if(lineInfo[i]['id'] === data['lineId']){
                                    return lineInfo[i]['lineNo'];
                                }
                            }
                            return data['lineNo'];
                        } },
                    { field: 'cellType', title: '电芯型号', align: 'center' ,width:200},
                    {field: 'cellState', width: 150,title: '电芯状态', align: 'center', templet: function (d) {
                            var a = common.parseValue(cellStates, d.cellState);
                            if (a) return a.name;
                            return d;
                        }
                    },
                    { field: 'inStation', title: '入站时间', align: 'center'  ,width:200},
                    { field: 'outStation', title: '出站时间', align: 'center' ,width:200},

                    { field: 'btmBlueWidth', title: '底部蓝膜折边宽度', align: 'center' ,width:200},
                    { field: 'sideBlueWidth', title: '侧边蓝膜重叠宽度', align: 'center' ,width:200},
                    { field: 'topOffset', title: '顶贴片粘贴偏移量', align: 'center' ,width:200},
                    { field: 'startTime', title: '测试开始时间', align: 'center' ,width:200},
                    { field: 'sizePress', title: '尺寸位/压力', align: 'center' ,width:200},
                    { field: 'insulationPress', title: '绝缘位/压力', align: 'center' ,width:200},
                    { field: 'sizeResult', title: '尺寸检测结果', align: 'center' ,width:200},
                    { field: 'insulationResult', title: '绝缘检测结果', align: 'center' ,width:200},
                    { field: 'weightResult', title: '重量检测结果', align: 'center' ,width:200},
                    { field: 'weight', title: '电芯重量', align: 'center' ,width:200},
                    { field: 'thickPressure', title: '厚度压力', align: 'center' ,width:200},
                    { field: 'unit', title: '单位', align: 'center' ,width:200},
                    { field: 'thick', title: '厚度', align: 'center' ,width:200},
                    // { field: 'width', title: '宽度', align: 'center' ,width:200},
                    { field: 'width1', title: '电芯宽度1', align: 'center' ,width:200},
                    { field: 'width2', title: '电芯宽度2', align: 'center' ,width:200},
                    { field: 'width3', title: '电芯宽度3', align: 'center' ,width:200},
                    { field: 'width4', title: '电芯宽度4', align: 'center' ,width:200},
                    { field: 'height1', title: '正极耳边高度', align: 'center' ,width:200},
                    { field: 'height2', title: '高度正极耳', align: 'center' ,width:200},
                    { field: 'height3', title: '负极耳边高度', align: 'center' ,width:200},
                    { field: 'height4', title: '高度负极耳', align: 'center' ,width:200},
                    { field: 'leakageCurrent', title: '漏电流', align: 'center' ,width:200},
                    { field: 'voltage', title: '测试电压', align: 'center' ,width:200},
                    { field: 'current', title: '测试电流', align: 'center' ,width:200},
                    { field: 'testTime', title: '测试时间', align: 'center' ,width:200},
                    { field: 'flowVersion', title: '流程版本', align: 'center' ,width:200},
                    { field: 'flowCode', title: '流程编码', align: 'center' ,width:200},
                    { field: 'remark', title: '备注', align: 'center' ,width:200},
                    { field: 'errorCode', title: '错误代码', align: 'center' ,width:200},
                    { field: 'workNo', title: '生产工单', align: 'center' ,width:200},
                    { field: 'flowVersion', title: '流程版本', align: 'center',width:200 },
                    { field: 'processName', title: '工序名称', align: 'center' ,width:200},
                    { field: 'workShift', title: '生产班次',  align: 'center' ,width:200},
                    { field: 'workPeople', title: '作业人员', align: 'center' ,width:200},
                    { field: 'deviceNo', title: '设备号', align: 'center' ,width:200},
                    { field: 'deviceState', title: '设备状态', align: 'center' ,width:200},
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
                                            lineId:lineId,
                                            workNo:workNo,
                                            cellBarCode:cellBarCode,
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
})