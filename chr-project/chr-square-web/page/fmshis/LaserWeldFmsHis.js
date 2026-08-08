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
                elem: "#laserweldList",
                id:'laserweldList',
                url:  common.fmsHisPath("/laserweldfmshis/list"),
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
                    { field: 'cellBarCode', title: '电芯条码', align: 'center',width:220 },
                    { field: 'lotNo', title: '电芯批次',minWidth: 150, align: 'center' },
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

                    { field: 'lcSpeed', title: '激光清洁速度', align: 'center' ,width:200},
                    { field: 'lcFrequency', title: '激光清洁频率', align: 'center'  ,width:200},
                    { field: 'washTime', title: '清洗次数', align: 'center' ,width:200},
                    { field: 'peakPower', title: '激光峰值功率', align: 'center' ,width:200},
                    { field: 'frequency', title: '频率', align: 'center' ,width:200},
                    { field: 'weldSpeed', title: '焊接速度', align: 'center' ,width:200},
                    { field: 'defocus', title: '离焦量', align: 'center' ,width:200},
                    { field: 'pulseWidth', title: '脉宽', align: 'center' ,width:200},
                    { field: 'offsetTop', title: '上钉偏移量', align: 'center' ,width:200},
                    { field: 'weldOffset', title: '焊接偏移量', align: 'center' ,width:200},
                    { field: 'protFlow', title: '保护气流量', align: 'center' ,width:200},
                    { field: 'tecStrength', title: '拉爆耐压强度', align: 'center' ,width:200},
                    { field: 'maxPenetration', title: '最大熔深', align: 'center' },
                    { field: 'maxWidth', title: '最大熔宽', align: 'center' ,width:200},
                    { field: 'effectivePenetration', title: '有效熔深', align: 'center' ,width:200},
                    { field: 'weldStation', title: '焊接工位', align: 'center' ,width:200},
                    { field: 'bnNo', title: '材料 B/N', align: 'center' ,width:200},
                    { field: 'result', title: '参数判定结果', align: 'center' ,width:200},
                    { field: 'weldCheck', title: '焊后检查结果', align: 'center' ,width:200},
                    { field: 'flowVersion', title: '流程版本', align: 'center' ,width:200},
                    { field: 'flowCode', title: '流程编码', align: 'center' ,width:200},
                    { field: 'laserZAway', title: '激光清洗Z轴距离', align: 'center' ,width:200},
                    { field: 'laserDefocus', title: '激光清洗离焦量', align: 'center' ,width:200},
                    { field: 'laserPower', title: '激光预焊功率', align: 'center' ,width:200},
                    { field: 'protectPress', title: '保护气压', align: 'center' },
                    { field: 'laserFullPower', title: '激光满焊功率', align: 'center' ,width:200},
                    { field: 'laserFullSpeed', title: '激光满焊速度', align: 'center' ,width:200},
                    { field: 'laserFullPulseWidth', title: '激光满焊脉宽', align: 'center' ,width:200},
                    { field: 'laserDefocusAmount', title: '激光预焊离焦量', align: 'center' ,width:200},
                    { field: 'laserProtFlow', title: '激光预焊保护气流量', align: 'center' ,width:200},
                    { field: 'dustWindSpeed', title: '除尘风速', align: 'center' ,width:200},
                    { field: 'remark', title: '备注', align: 'center',width:200 },
                    { field: 'errorCode', title: '错误代码', align: 'center',width:200 },

                    { field: 'workNo', title: '生产工单', align: 'center' ,width:200},
                    { field: 'flowVersion', title: '流程版本', align: 'center',width:200 },
                    { field: 'processName', title: '工序名称', align: 'center' ,width:200},
                    { field: 'workShift', title: '生产班次',  align: 'center',width:200 },
                    { field: 'workPeople', title: '作业人员', align: 'center',width:200 },
                    { field: 'deviceNo', title: '设备号', align: 'center',width:200 },
                    { field: 'deviceState', title: '设备状态', align: 'center',width:200 },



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
                                            workNo:workNo,
                                            lineId:lineId,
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