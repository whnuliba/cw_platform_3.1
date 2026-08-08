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
        elem: "#carryTaskInfoList",
        id: 'carryTaskInfoList',
        url: common.wcsPath("/carrytaskinfo/guest/getcarrytaskinfo"),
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
            {
                field: 'index', title: '序号', align: 'center', rowspan: 2, width: 60, templet: function (d) {
                    return d.LAY_INDEX;
                }
            },
            {field: 'taskId', title: 'taskId', rowspan: 2, hide: true, minWidth: 100, align: "center"},
            {field: 'taskGroupId', title: 'taskGroupId', rowspan: 2, hide: true, minWidth: 100, align: "center"},
            {title: '任务信息', align: 'center', colspan: 6},
            {title: '托盘信息', align: 'center', colspan: 4},
            {title: '起始位置', align: 'center', colspan: 7},
            {title: '目标位置', align: 'center', colspan: 7},
            {title: '执行信息', align: 'center', colspan: 6}],


            [{field: 'taskNum', title: '任务号', align: 'center', width: 70},

                {
                    field: 'carryType', title: '搬运类型', align: 'left', width: 150, templet: function (data) {
                        return constPcs.GetName(data['carryType'], "GetCarryType");
                    }
                },
                {
                    field: 'taskState', title: '任务状态', align: 'left', width: 100, templet: function (data) {
                        return constPcs.GetName(data['taskState'], "GetTaskState");
                    }
                },
                {
                    field: 'taskType', title: '任务类型', align: 'left', width: 100, templet: function (data) {
                        return constPcs.GetName(data['taskType'], "GetTaskType");
                    }
                },
                {field: 'roadName', title: '搬运路径', align: 'left', width: 450},
                {field: 'carryPriority', title: '优先级', align: 'center', width: 70},

                {field: 'pltCode', title: '托盘条码', align: 'left', width: 110},
                {field: 'pltCateName', title: '托盘类型', align: 'left', width: 110},
                {field: 'matlCateName', title: '物料类别', align: 'left', width: 85},
                {field: 'isNullPlt', title: '是否空盘', align: 'left', width: 85},

                {
                    field: 'fromLocType', title: '位置类型', align: 'left', width: 85, templet: function (data) {
                        return constPcs.GetName(data['fromLocType'], "GetLocType");
                    }
                },
                {field: 'fromLocName', title: '位置名称', align: 'left', width: 160},
                {field: 'fromCtrlCode', title: '调度号', align: 'left', width: 100},
                {
                    field: 'fromMatlState', title: '电池状态', align: 'left', width: 180, templet: function (data) {
                        return constPcs.GetName(data['fromMatlState'], "GetMatlState");
                    }
                },
                {
                    field: 'fromCodeState', title: '扫码状态', align: 'left', width: 160, templet: function (data) {
                        return constPcs.GetName(data['fromCodeState'], "GetCodeState");
                    }
                },
                {
                    field: 'fromMesState', title: '接口状态', align: 'left', width: 160, templet: function (data) {
                        return constPcs.GetName(data['fromMesState'], "GetMesState");
                    }
                },
                {
                    field: 'fromDirState', title: '电芯状态', align: 'center', width: 90, templet: function (data) {
                        return constPcs.GetName(data['fromDirState'], "GetDirState");
                    }
                },

                {
                    field: 'toLocType', title: '位置类型', align: 'center', width: 85, templet: function (data) {
                        return constPcs.GetName(data['toLocType'], "GetLocType");
                    }
                },
                {field: 'toLocName', title: '位置名称', align: 'left', width: 160},
                {field: 'toCtrlCode', title: '调度号', align: 'left', width: 100},
                {
                    field: 'toMatlState', title: '电池状态', align: 'left', width: 220, templet: function (data) {
                        return constPcs.GetName(data['toMatlState'], "GetMatlState");
                    }
                },
                {
                    field: 'toCodeState', title: '扫码状态', align: 'center', width: 100, templet: function (data) {
                        return constPcs.GetName(data['toCodeState'], "GetCodeState");
                    }
                },
                {
                    field: 'toMesState', title: '接口状态', align: 'center', width: 160, templet: function (data) {
                        return constPcs.GetName(data['toMesState'], "GetMesState");
                    }
                },
                {
                    field: 'toDirState', title: '电芯状态', align: 'center', width: 100, templet: function (data) {
                        return constPcs.GetName(data['toDirState'], "GetDirState");
                    }
                },

                {field: 'postState', title: '下达状态', align: 'center', width: 100, templet: function (data) {
                        return constPcs.GetName(data['postState'], "GetTaskPostState");
                    }},
                {field: 'postCount', title: '下达次数', align: 'center', width: 100},
                {field: 'execState', title: '执行状态', align: 'center', width: 100},
                {field: 'createTime', title: '创建时间', align: 'center', width: 145},
                {field: 'postTime', title: '下达时间', align: 'center', width: 145},
                {field: 'finishTime', title: '完成时间', align: 'center', width: 145},
                {title: '操作', minWidth: 175, templet: '#carryTaskInfoListBar', fixed: "right", align: "center"}
            ]]
        // , skin: 'row' //表格风格
        // , size:'sm'
        , size: 'sm'
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit: 15 //每页默认显示的数量
        , done: function () {
            soulTable.render(this);
        }
    });

    function getWhere() {
        var taskNum = $(".taskNum").val();
        var pltCode = $(".pltCode").val();
        var carryType = $(".carryType").val();
        var matlCateName = $(".matlCateName").val();
        var bTime = $("#bTime").val();
        var eTime = $("#eTime").val();
        var data =
            {
                requestData: {
                    taskNum: taskNum,
                    pltCode: pltCode,
                    carryType: carryType,
                    matlCateName: matlCateName,
                    bTime: bTime,
                    eTime: eTime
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
        $(".carryType option:first").prop("selected", 'selected');
    })

    function carryTaskDetailInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1366px', '768px'],
            title: "子任务明细",
            type: 2,
            content: "carryTaskDetailInfo.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".taskGroupId").val(edit.taskGroupId);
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

    function cancle(edit) {
        layer.confirm('是否确认取消任务？', {
            btn: ['确认', '取消'], //可以无限个按钮
        }, function (index, layero) {
            httputil.post({
                url: common.wcsPath("/carrytaskinfo/CancelCarryTask"),
                data: JSON.stringify({
                    id: edit['taskId'],
                })
            }, function (data) {
                if (data === null || data === '') {
                    layer.closeAll("iframe");
                    //刷新父页面
                    parent.location.reload();
                } else {
                    layer.alert("修改失败！  -  " + data)
                }
            }, function (err) {

            });
        }, function (index, layero) {

        });
    }

    //列表操作
    table.on('tool(carryTaskInfoList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'flow') { //编辑
            carryTaskDetailInfo(data);
        } else if (layEvent == 'cancel') {
            cancle(data);
        }
    });


    var constPcsArray = constPcs.GetArray();
    for (var i = 0; i < constPcsArray['GetCarryType'].length; i++) {
        $('#carryType').append('<option value=' + constPcsArray['GetCarryType'][i]['Id'] + '>' + constPcsArray['GetCarryType'][i]['Name'] + '</option>')
    }
    form.render();

})