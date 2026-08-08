layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function ()
{
        var form = layui.form,
            layer = parent.layer === undefined ? layui.layer : top.layer,
            $ = layui.jquery,
            httputil = layui.httputil,
            common = layui.common,
            laytpl = layui.laytpl,
            soulTable=layui.soulTable,
            table = layui.table;
            var tableIns = table.render({
                elem: "#orderList",
                id:'orderList',
                url:  common.fmsPath("/order/get-orders"),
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
                    { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
                    { field: 'orderNo', title: '内部单号',minWidth:120, align: 'center' },
                    {
                        field: 'status', title: '状态',minWidth:100, align: 'center', templet: function (d) {

                            if(d.status == "0" ) return "运行中";
                            if(d.status == "1" ) return "暂停";
                            if(d.status == "2" ) return "取消";
                            if(d.status == "3" ) return "结束";
                            if(d.status == "4" ) return "未激活";

                        }
                    },
                    { field: 'lotNo', title: '批次编码',minWidth:150, align: 'center' },
                    { field: 'cellType', title: '电池型号',minWidth:150, align: 'center' },
                    { field: 'createTime', title: '创建时间',minWidth:200, align: 'center' },
                    { field: 'plannedStartDate', title: '开始时间',minWidth:200, align: 'center' },
                    { field: 'plannedCompletionDate', title: '结束时间',minWidth:200, align: 'center' },
                    { field: 'mfgOrderName', title: '外部单号',minWidth:150, align: 'center' },
                    { field: 'factoryName', title: '工厂',minWidth:150, align: 'center' },
                    { field: 'orderTypeName', title: '订单类型',minWidth:150, align: 'center' },
                    { field: 'orderStatusName', title: '订单状态',minWidth:150, align: 'center' },
                    { field: 'productName', title: '产出编号',minWidth:150, align: 'center' },
                    { field: 'productRevision', title: '产出版本',minWidth:150, align: 'center' },
                    { field: 'qty', title: '订单数量',minWidth:120, align: 'center' },
                    { field: 'uomName', title: '单位',minWidth:100, align: 'center' },
                    { field: 'mfgLineName', title: '线体',minWidth:150, align: 'center' },
                    { field: 'isSAPSync', title: 'SAP同步',minWidth:100, align: 'center' },
                    { field: 'workCenterName', title: '工作中心',minWidth:100, align: 'center' },
                    { field: 'reportQty', title: '报工数量',minWidth:100, align: 'center' },
                    { title: '操作',field:true, minWidth: 175, templet: '#orderListBar', fixed: "right", align: "left" }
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
                    var orderNo =$(".orderNo").val();
                    tableIns.reload({
                        page: {
                            curr: 1 //重新从第 1 页开始
                        },
                        where: {
                            requestData: {orderNo:orderNo}
                        }
                    },'data')
                });

                 $(".addNews_btn").click(function () {
                     addOrder();
                 })

     function addOrder(edit){
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "编辑工单",
            type: 2,
            content: "orderAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".orderNo").val(edit.orderNo);
                    body.find(".reportQty").val(edit.reportQty);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工单列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
     }

    //批量删除
    $(".delAll_btn").click(function () {
        form.val('example',{
            orderNo:'',
        })
    })

    //列表操作
    table.on('tool(orderList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addOrder(data);
        }
        else if(layEvent==='forceComplete'){
            layer.confirm('确定强制结束此工单吗？工单结束后需要新的工单补充，否则将会影响上料或者成品出库！！', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/order/force-complete"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
        else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此工单吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/order/del"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
    });
})