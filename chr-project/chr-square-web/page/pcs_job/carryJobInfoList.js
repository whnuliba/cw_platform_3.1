layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate', 'constPcs'], function () {

    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
        constPcs = layui.constPcs,
        table = layui.table;
    var laydate = layui.laydate;
    //执行laydate实例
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
        elem: "#carryJobInfoList",
        id: 'carryJobInfoList',
        url: common.wcsPath("/JobData/guest/GetCarryJob"),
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
                common.reloadLoginPage();
            } else if(res.code == 500) {
                layer.alert('请求失败！' + res.data)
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
        where: getWhere(),
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        cols: [[
            /*            {field:'index', title: '序号', width: 80, templet: function(d) {
                                return d.LAY_INDEX;
                            }},*/
            {
                field: 'SortNum', title: '状态', align: 'center', width: 60, templet: function (data) {
                    return data['UseState'] == 1 ? "<i class='layui-icon' style='color: green'>&#xe617;</i>" : "<i class='layui-icon' style='color: red'>&#xe617;</i>";
                }
            },
            {field: 'SortNum', title: '序号', align: 'center',width:60},
            {field: 'JobId', title: 'JobId', hide: true, minWidth: 100, align: "center"},
            {field: 'TimeId', title: 'TimeId', hide: true, minWidth: 100, align: "center"},
            // { field: 'taskGroupId', title: 'taskGroupId',rowspan: 2 ,hide:true, minWidth: 100, align: "center" },
            {field: 'JobGroup', title: '任务分组', align: 'left', width: 120},
            {field: 'JobCode', title: '任务编码', align: 'left', width: 85},
            {field: 'JobName', title: '任务名称', align: 'left', width: 420},
            {field: 'TimeName', title: '执行计划', align: 'left', width: 140},
            {field: 'ComName', title: '组件类型', align: 'left', width: 400},
            {field: 'TaskSelector', title: '任务选择', width: 250, align: 'left'},
            {field: 'LockName', title: '锁名称', width: 150, align: 'left'},
            {
                field: 'CtrlTag', title: '控制标识', align: 'center', width: 100, templet: function (data) {
                    return constPcs.GetName(data['CtrlTag'],"GetJobCtrlTag");
                }
            },
            {
                field: 'UseState', title: '使用标识', align: 'center', width: 80, templet: function (data) {
                    return constPcs.GetName(data['UseState'],"GetUseState");
                }
            },
            {field: 'JobText', title: '任务描述', align: 'left', width: 800},
            {title: '操作', width: 175, templet: '#carryJobInfoListBar', fixed: "right", align: "center"}
        ]]
        // , skin: 'row' //表格风格
        // , size:'sm'
        , size: 'sm'
        , even: true
        // , height: 'full-20'
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit: 15 //每页默认显示的数量
        , done: function () {
            soulTable.render(this);
        }
    });

    function getWhere() {
        var SortNum = $(".SortNum").val();
        var JobGroup = $(".JobGroup").val();
        var JobCode = $(".JobCode").val();
        var CtrlTag = $(".CtrlTag").val();
        var UseState = $(".UseState").val();
        var data =
            {
                requestData: {
                    sortNum: SortNum,
                    jobGroup: JobGroup,
                    jobCode: JobCode,
                    ctrlTag: CtrlTag,
                    useState: UseState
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
            where: getWhere()
        }, 'data')
    });
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
        $(".CtrlTag option:first").prop("selected", 'selected');
        $(".UseState option:first").prop("selected", 'selected');
    })

    function carryJobItemInfoList(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1366px', '500px'],
            title: "子任务明细",
            type: 2,
            content: "carryJobDetailInfoList.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".JobId").val(edit.JobId);
                    form.render();
                }
    /*            setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)*/
            }
        })
    /*    //layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })*/
    }

    function stateUpdate(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:'400px',
            btn: ['提交', '取消'],
            title: "状态变更",
            type: 2,
            content: "funcUpdeteState.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".JobId").val(edit.JobId);
                    body.find("#cacheCountDiv").css("display","none");
                    body.find("#PostUrl").val("UpdateCarryJobUseState");
                    form.render();
                }
            },
            yes: function (index, layero) {
                var iframeWin = window[layero.find('iframe')[0]['name']];//得到iframe页的窗口对象
                /**提交变更请求*/
                iframeWin.updateUseState();
            }
        })
    }

    //列表操作
    table.on('tool(carryJobInfoList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'detail') { //编辑
            carryJobItemInfoList(data);
        } else if (layEvent == 'stateUpdate') {
            stateUpdate(data);
        }
    });

})