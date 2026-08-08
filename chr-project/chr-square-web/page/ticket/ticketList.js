layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;

    var tableIns = table.render({
        elem: "#ticketList",
        url:  common.authPath("/ticket/list"),
        method: "post",
        where:getWhere(),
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
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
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
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'interfaceName', title: '接口名称', align: 'left' },
            { field: 'code', title: '设备编码', minWidth: 100, align: "left" },
            { field: 'bizCode', title: '业务编码',minWidth: 250, align: 'left' },

            { field: 'ip', title: '设备IP', align: 'center' },
            { field: 'createTime', title: '创建日期', align: 'center' },
            { field: 'createUser', title: '创建人', align: 'center' },
            {
                field: 'type', title: '令牌类型', align: 'center', templet: function (d) {
                    return d.type == "1" ? "禁用业务编码" : "启用业务编码";
                }
            },
            { field: 'ticket', title: '令牌', align: 'center' },
            { title: '操作', minWidth: 175, templet: '#ticketListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size : 'sm'
        , limit:15 //每页默认显示的数量
    });
    function getWhere(){
        var interfaceName =$(".interfaceName").val();
        var bizCode =$(".bizCode").val();
        var code =$(".code").val();
        var ip =$(".ip").val();
        var type =$(".type").val();
        var data =
            {
                requestData: {
                    code:code,
                    bizCode:bizCode,
                    type:type,
                    interfaceName:interfaceName,
                    ip:ip
                }
            }
        return data;
    }
    $(".delAll_btn").click(function () {
        form.val('example',{
            code:'',
            bizCode:'',
            type:'',
            interfaceName:'',
            ip:''
        })
    })

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: getWhere()
        },'data')
    });

    //添加用户
    function addTicketInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加令牌",
            type: 2,
            area: ["768px","500px"],
            content: "ticketAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".interfaceName").val(edit.interfaceName);
                    body.find(".code").val(edit.code);
                    body.find(".bizCode").val(edit.bizCode);
                    body.find(".type").val(edit.type);
                    body.find(".ip").val(edit.ip);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        // layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }
    $(".addNews_btn").click(function () {
        addTicketInfo();
    })
    //列表操作
    table.on('tool(ticketList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addTicketInfo(data);
        }  else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此令牌吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.authPath("/ticket/del"),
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
