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
    var protocol = [];
    function tableData() {
        var _tableIns = table.render({
            elem: "#deviceInfoList",
            id:'deviceInfoList',
            url:  common.fmsPath("/deviceinfo/getdeviceinfo"),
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
                { field: 'createTime', title: '时间', align: 'center' ,width:200,hide:true},
                { field: 'deviceNo', title: '设备编号', align: 'center' },
                { field: 'deviceName', title: '设备名称', align: 'center' },
                { field: 'IP', title: 'IP', align: 'center' },
                { field: 'port', title: 'Port', align: 'center' },
                { field: 'protocol', title: '通讯协议', align: 'center' ,templet:function (d) {
                        var result = "";
                        if(typeof protocol ==="object"){
                            $(protocol).each(function(i,da){
                                if(d.protocol==da.value)
                                {result = da.name;}
                            });
                        }
                        return result;
                    }},
                { field: 'protocolDesc', title: '通讯明细', align: 'center' },
                { field: 'connectionStr', title: '连接串', align: 'center' },
                { field: 'useState', title: '使用状态', align: 'center' },
                { title: '操作', minWidth: 175, templet: '#deviceInfoListBar', fixed: "right", align: "center" }
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , page: true //是否显示分页
            , limits: [10, 15, 20]
            , size : 'sm'
            , limit:15 //每页默认显示的数量
            ,done:function(){
                soulTable.render(this);
            }
        });
        return _tableIns;
    }
    var tableIns = {};
    init();
    function init(){
        httputil.post({url:common.fmsPath("/constant/protocol-type")},function(data){
            $(".protocol").empty();
            $(".protocol").append("<option value=''>请选择</option>");
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    protocol.push(da);
                    $(".protocol").append("<option value='"+da.value+"'>"+da.name+"</option>");
                });
                form.render('select' );
                tableIns =  tableData();
            }

        },function(data){
            layer.alert("类型初始化失败:"+data.data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }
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
    function addDeviceInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加设备",
            type: 2,
            content: "DeviceAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".deviceNo").val(edit.deviceNo);
                    body.find(".deviceName").val(edit.deviceName);
                    body.find(".ip").val(edit.IP);
                    body.find(".port").val(edit.port);
                    body.find(".protocol").val(edit.protocol);
                    body.find(".protocol1").val(edit.protocol);
                    body.find(".protocolDesc").val(edit.protocolDesc);
                    body.find(".connectionStr").val(edit.connectionStr);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回设备列表', '.layui-layer-setwin .layui-layer-close', {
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
    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where:getWhere()
        },'data')
    });
    $(".addNews_btn").click(function () {
        addDeviceInfo();
    })
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
    })
    table.on('tool(deviceInfoList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addDeviceInfo(data);
        }  else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此设备吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/deviceinfo/del"),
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