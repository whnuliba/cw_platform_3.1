layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable','laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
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

    var cron = {};

    var tableIns = table.render({
        elem: "#scheduleList",
        url: common.fmsPath("/fmstomesinter/list"),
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
                layer.alert("访问拒绝" + res.data, {icon: 6});
            } else if (res.code == 402) {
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
            pageName: 'current',
            limitName: 'pageSize'
        },
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        cols: [[
            {
                field: 'sendState', title: '状态', align: 'center', width: 60, templet: function (data) {
                    return data['sendState'] == 1 ? "<i class='layui-icon' style='color: green'>&#xe617;</i>" : "<i class='layui-icon' style='color: red'>&#xe617;</i>";
                }
            },
            {
                field: 'index', title: '序号', width: 80, templet: function (d) {
                    return d.LAY_INDEX;
                }, align: "center"
            },
            {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
            {field: 'bizCode', title: '业务编码', align: 'left', width: 180},
            {
                field: 'sendState', title: '发送状态', width: 120, align: "center", templet: function (data) {
                    var sendState = '';
                    if (data.sendState == 1) {
                        sendState = '请求成功';
                    }
                    else if (data.sendState == 2) {
                        sendState = '请求失败';
                    }
                    else if (data.sendState == 3) {
                        sendState = '请求取消';
                    }
                    else if (data.sendState == 0) {
                        sendState = '等待上传';
                    }
                    return sendState;
                }
            },
            // {field: 'status', title: '类型', align: 'center'},
            // {field: 'bizName', title: '业务名称', edit: 'text', align: 'center', width: 130},
            {field: 'content', title: '请求内容', align: 'center', width: 300},
            {field: 'createTime', title: '创建时间', align: 'center', width: 150},
            {field: 'lastModifyTime', title: '修改时间', align: 'center', width: 150},
            {field: 'postTime', title: '响应时间', align: 'center', width: 80},
            {field: 'postCount', title: '失败次数', align: 'center', width: 80},

            {field: 'resourceKey', title: '资源号', align: 'center', width: 520},
            {field: 'message', title: '异常', align: 'center', width: 520},
            /*    {
                    title: '操作', minWidth: 120, templet: function (data) {
                        console.log(data)
                        if(data.postCount != null && parseInt(data.postCount) % 10 == 0){
                            return '<a class="layui-btn layui-btn-xs" lay-event="edit">手工触发</a>';
                        }
                        return '';
                    }, fixed: "right", align: "center"
                }*/
            {title: '操作', minWidth: 120, templet: '#fms2mesListBar', fixed: "right", align: "center"}
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size: 'sm'
        , limit: 15 //每页默认显示的数量
    });

    /**重置参数*/
    $(".delAll_btn").click(function () {
        form.val('example', {
            bizCode: '',
            content: '',
            sendState: ''
        })
        $(".layui-input").val("");
    })


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var bizCode = $(".bizCode").val();
        var sendState = $(".sendState").val();
        var content = $(".content").val();
        var bTime = $(".bTime").val();
        var eTime = $(".eTime").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {bizCode: bizCode, sendState: sendState,
                    content: content, bTime: bTime,
                    eTime: eTime}
            }
        }, 'data')
    });

    table.on('edit(scheduleList)', function (obj) { //注：edit是固定事件名，test是table原始容器的属性 lay-filter="对应的值"

        cron = obj.data;
    });

    //添加用户
    function addProcessInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加工序",
            type: 2,
            content: "scheduleAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".processCode").val(edit.processCode);
                    body.find(".processName").val(edit.processName);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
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

    $(".addNews_btn").click(function () {
        addProcessInfo();
    })


    table.on('tool(scheduleList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') {
            edit(data);
        }
    })

    function edit(data) {
        if (data.sendState == 1) {
            layer.msg('当前数据请求成功,无需重新触发！')
            return false;
        }
        httputil.post({
            url: common.fmsPath("/fmstomesinter/reloadPostCount"),
            data: JSON.stringify({
                data: {
                    id: data.id,
                    postCount: 0
                }
            })
        }, function (data) {
            //刷新父页面
            tableIns.reload();
        });
    }
})
