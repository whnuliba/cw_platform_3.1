layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable', 'laydate'], function ()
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

            var d = new Date();
            var min = d.getMinutes()
            d.setMinutes(min - 10, 0, 0);
            laydate.render({
                elem: '#bTime',
                value: d,
                type: 'datetime'
            });
            laydate.render({
                elem: '#eTime',
                type: 'datetime'
            });


            var tableIns = table.render({
                elem: "#orderList",
                id:'orderList',
                url:  common.fmsPath("/cell-complete-product-order/list"),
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
                contentType: "application/json",
                request: {
                    pageName:'current',
                    limitName:'pageSize'
                },
               // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
                cols: [[
                    {field:'index', title: '序号', width: 80, templet: function(d) {
                            return d.LAY_INDEX;
                    }},
                    { field: 'id', title: 'id',hide:true, width: 100, align: "center" },
                    { field: 'cellBarCode', title: '电芯条码',width:220, align: 'center' },
                    { field: 'trayNo', title: '托盘编号',width:160, align: 'center' },
                    { field: 'lineId', title: '线体',width:160, align: 'center' ,templet:function(data){
                            for (let i = 0; i < lineInfo.length; i++) {
                                if(lineInfo[i]['id'] === data['lineId']){
                                    return lineInfo[i]['lineNo'];
                                }
                            }
                            return data['lineId'];
                        } },
                    { field: 'orderNo', title: '内部工单',width:160, align: 'center' },
                    { field: 'extOrderNo', title: '外部工单',width:160, align: 'center' },
                    { field: 'sapNo', title: 'SAP工单',width:160, align: 'center' },
                    { field: 'outTime', title: '出时间',minWidth:200, align: 'center' },
                    { field: 'rackCode', title: '货架号',width:100 , align: 'center' },
                    { field: 'channel', title: '通道',width:120, align: 'center' },

                ]]
                // , skin: 'row' //表格风格
                , even: true
                , size : 'sm'
                , page: true //是否显示分页
                , limits: [10, 15, 20]
                , limit:15 //每页默认显示的数量
                ,done:function(){
                    soulTable.render(this);
                }
            });
                //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
                $(".search_btn").on("click", function () {
                    let cellBarCode =$(".cellBarCode").val();
                    let trayNo =$(".trayNo").val();
                    let orderNo =$(".orderNo").val();
                    let bTime =$(".bTime").val();
                    let eTime =$(".eTime").val();
                    tableIns.reload({
                        page: {
                            curr: 1 //重新从第 1 页开始
                        },
                        where: {
                            requestData: {cellBarCode:cellBarCode, trayNo:trayNo, orderNo:orderNo
                                , bTime:bTime, eTime:eTime}
                        }
                    },'data')
                });



    //批量删除
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
      /*  form.val('example',{
            cellBarCode:'',
            trayNo:'',
            orderNo:'',
            bTime:'',
            eTime:'',
        })*/
    })

})