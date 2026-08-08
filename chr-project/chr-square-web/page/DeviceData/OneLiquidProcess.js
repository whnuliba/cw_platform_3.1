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
                elem: "#oneLiquidProcessList",
                id:'oneLiquidProcessList',
                url:  common.fmsPath("/oneliquidprocess/getoneliquidprocess"),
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
                    { field: 'cellBarCode', title: '电芯条码',  align: 'center' ,width:220},
                    { field: 'lotNo', title: '电芯批次', minWidth: 150, align: 'center' },
                    { field: 'cellType', title: '电芯型号', align: 'center' ,width:200},
                    { field: 'cellState', title: '电芯状态', align: 'center' ,width:200},

                    { field: 'inStation', title: '入站时间',  align: 'center'  ,width:200},
                    { field: 'outStation', title: '出站时间',  align: 'center' ,width:200},

                    { field: 'vacuumBeforeInjection', title: '注液前真空度', align: 'center' ,width:200},
                    { field: 'electrolyteContent', title: '电解液氢氟酸含量', align: 'center' ,width:200},
                    { field: 'cellBeforeWeight', title: '电芯注液前的重量', align: 'center' ,width:200},
                    { field: 'cellAfterWeight', title: '电芯注液后的重量', align: 'center',width:200 },
                    { field: 'liquidRate', title: '注液量', align: 'center' ,width:200},
                    { field: 'holdingTime', title: '保压时间', align: 'center' ,width:200},
                    { field: 'cupNo', title: '杯体号', align: 'center' ,width:200},

                    { field: 'workNo', title: '生产工单',  align: 'center' ,width:200},
                    { field: 'processName', title: '工序名称',  align: 'center' ,width:200},
                    { field: 'workShift', title: '生产班次',  align: 'center' ,width:200},
                    { field: 'deviceState', title: '设备状态',  align: 'center' ,width:200},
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
                    var data =
                        {
                            requestData: {
                                lotNo:lotNo,
                                cellType:cellType,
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
                 })
})