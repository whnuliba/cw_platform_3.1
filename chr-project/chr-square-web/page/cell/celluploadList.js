layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate'], function () {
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
    var lineInfo = [];
    httputil.post({
        url: common.fmsPath("/line/guest/all")
    }, function (data) {
        lineInfo = data;
        $(data).each(function (i, da) {
            $(".lineNo").append("<option value='" + da.lineNo + "'>" + da.lineNo + "</option>>")
        });
        form.render('select');
    });
    //初始化工序
    //获取工序
    httputil.post({
        url: common.fmsPath("/process/getall")
    }, function (data) {
        $(".processId").empty();
        $(".processId").append("<option value=''>当前工序</option>>")
        $(data).each(function (i, da) {
            $(".processId").append("<option value='" + da.id + "'>" + da.processName + "</option>>")
        });
        form.render('select');
    });
    var tableIns;
    var cellStates = [];
    httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
        cellStates = data;
        //初始查询条件
        $(".cellState").empty();
        $(".cellState").append("<option value=''>电芯状态</option>")
        $(cellStates).each(function (i, d) {
            $(".cellState").append("<option value='" + d.value + "'>" + d.name + "</option>")
        });
        form.render("select");
        tableIns = initTable();
    }, function (err) {

    });

    function initTable() {
        return table.render({
            elem: "#celluploadList",
            url: common.fmsPath("/cell/getcells"),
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
            toolbar: true,
            defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
                title: '提示'
                , layEvent: 'LAYTABLE_TIPS'
                , icon: 'layui-icon-tips'
            }],
            cols: [[
                {
                    field: 'index', title: '序号', width: 60, align: "center", templet: function (d) {
                        return d.LAY_INDEX;
                    }
                },
                {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
                {field: 'cellBarCode', title: '电芯条码', minWidth: 220, align: "center"},
                {
                    field: 'lineNo', title: '线体', width: 145, align: "center", templet: function (data) {
                        for (let i = 0; i < lineInfo.length; i++) {
                            if (lineInfo[i]['id'] === data['lineNo']) {
                                return lineInfo[i]['lineNo'];
                            }
                        }
                        return data['lineNo'];
                    }
                },
                {field: 'orderNo', title: '工单', minWidth: 120, align: "center"},
                {field: 'lotNo', title: '批次', minWidth: 150, align: "center"},
                {field: 'trayNo', title: '托盘条码', minWidth: 150, align: "center"},
                {field: 'channel', title: '通道', width: 60, align: "center"},
                {field: 'processName', title: '当前工序', minWidth: 150, align: 'center'},
                {field: 'createTime', title: '创建日期', width: 200, align: 'center'},
                {field: 'lastModifyTime', title: '修改日期', width: 200, align: 'center'},
                {field: 'createUser', hide: true, title: '创建人', align: 'center'},
                {field: 'cellState', title: '电芯状态', hide: true, align: 'center'},
                {
                    field: 'lineState', width: 200, title: '上线状态', align: 'center', templet: function (d) {
                        if (d.lineState == 0) {
                            return '上料';
                        } else if (d.lineState == 1) {
                            return '生产中';
                        } else if (d.lineState == 2) {
                            return '化成报工';
                        } else if (d.lineState == 3) {
                            return '包膜报工';
                        } else if (d.lineState == 4) {
                            return '下线';
                        }
                        return d.lineState;
                    }
                },
                {
                    field: 'cellStateName', width: 200, title: '电芯状态', align: 'center', templet: function (d) {
                        var a = common.parseValue(cellStates, d.cellState);
                        if (a) return a.name;
                        return d;
                    }
                },
                // {
                //     field: 'lineState', title: '上线状态', align: 'center', templet: function (d) {
                //         if (d.lineState == "0") return "上料";
                //         if (d.lineState == "1") return "生产中";
                //         if (d.lineState == "2") return "下线";
                //     }
                // },
                {field: 'firstInjectWeight', title: '一注前重', minWidth: 100, align: 'right'},
                {field: 'secondInjectWeight', title: '二注后重', width: 100, align: 'right'},
                {field: 'ocv1', title: 'ocv1', width: 100, align: 'right'},
                {field: 'ir1', title: 'ir1', width: 80, align: 'right'},
                {field: 'ocv2', title: 'ocv2', width: 100, align: 'right'},
                {field: 'ir2', title: 'ir2', width: 80, align: 'right'},
                {field: 'k1', title: 'K值', width: 120, align: 'right'},
                {field: 'ocv3', title: 'ocv3', width: 100, align: 'right'},
                {field: 'ir3', title: 'ir3', width: 80, align: 'right'},
                {field: 'dcr1', title: 'dcr1', width: 100, align: 'right'},
                {field: 'dcrOcv1', title: 'dcrOcv1', width: 100, align: 'right'},
                {field: 'capacity', title: '容量', width: 150, align: 'right'},
                {field: 'voltage', title: 'DCR电压', width: 100, align: 'right'},
                {
                    field: 'status', title: '数据导入', minWidth: 100, align: 'center', templet: function (d) {
                        if (d.status == "1") return "自动";
                        if (d.status == "2") return "手工";
                    }
                },
                {field: 'stopProcessName', minWidth: 150, title: '拦截工序', align: 'center'},
                {field: 'reason', title: '拦截原因', minWidth: 100, align: 'center'},
                {field: 'errorCode', title: '异常码', minWidth: 100, align: 'center'},
                {field: 'remark', title: '备注', minWidth: 150, align: 'left'},
                {title: '操作', minWidth: 250, fixed: true, templet: '#celluploadListBar', fixed: "right", align: "left"}
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , size: 'sm'
            , page: true //是否显示分页
            , limits: [10, 15, 20, 24, 36]
            , limit: 15 //每页默认显示的数量
        });
    }


    function getWhere() {
        var lineNo = $(".lineNo").val();
        var orderNo = $(".orderNo").val();
        var lotNo = $(".lotNo").val();
        var cellBarCode = $(".cellBarCode").val();
        var cellType = $(".cellType").val();
        var processId = $(".processId").val();
        var lineState = $(".lineState").val();
        var cellState = $(".cellState").val();
        var trayNo = $(".trayNo").val();
        var bTime = $("#bTime").val();
        var eTime = $("#eTime").val();
        var data =
            {
                requestData: {
                    lineNo: lineNo,
                    orderNo: orderNo,
                    lotNo: lotNo,
                    cellType: cellType,
                    processId: processId,
                    cellBarCode: cellBarCode,
                    lineState: lineState,
                    cellState: cellState,
                    trayNo: trayNo,
                    bTime: bTime,
                    eTime: eTime
                }
            }
        return data;
    }

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var lineNo = $(".lineNo").val();
        var orderNo = $(".orderNo").val();
        var lotNo = $(".lotNo").val();
        var cellBarCode = $(".cellBarCode").val();
        var lineState = $(".lineState").val();
        var cellState = $(".cellState").val();
        var trayNo = $(".trayNo").val();
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: getWhere()
        }, 'data')
    });

    //流程明细
    function cellFlowDts(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1366px', '768px'],
            title: "流转明细",
            type: 2,
            content: "cellFlowList.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".cellId").val(edit.id);
                    body.find(".cellBarCode").val(edit.cellBarCode);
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

    function changeProc(edit) {
        if(edit['lineState'] == 3){
            layer.alert('当前电芯上线状态为包膜报工、无法进行工艺变更。')
            return;
        }
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['600px', '300px'],
            title: "变更工序：电芯:" + edit.cellBarCode,
            type: 2,
            content: "cellChangeProcess.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".cellBarCode").val(edit.cellBarCode);
                    body.find(".processCode").val(edit.processId);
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

    $(".addCell").on("click", function () {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['900px', '600px'],
            title: "电芯手工增加",
            btn: ['提交', '取消'],
            type: 2,
            content: "cellAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                form.render();
            }, yes: function (index, layero) {
                var iframeWin = window[layero.find('iframe')[0]['name']];//得到iframe页的窗口对象
                /**提交变更请求*/
                iframeWin.addCell();
            }
        })
    });

    $(".addNews_btn").click(function () {
        addProcessInfo();
    })
    //批量删除
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
        $(".lineNo option:first").prop("selected", 'selected');
        $(".processId option:first").prop("selected", 'selected');
        $(".cellState option:first").prop("selected", 'selected');
    })
    //列表操作
    table.on('tool(celluploadList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'flow') { //编辑
            cellFlowDts(data);
        } else if (layEvent === 'change') { //编辑
            changeProc(data);
        } else if (layEvent === 'split') { //编辑
            layer.confirm('从托盘' + data.trayNo + '中接触该电芯' + data.cellBarCode + '吗？此操作有风险，请谨慎！！', {
                icon: 3,
                title: '提示信息'
            }, function (index) {
                httputil.post({
                    url: common.fmsPath("/cell/single-split"),
                    data: JSON.stringify({data: data.cellBarCode})
                }, function (data) {
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
    });

    $(".deleteCell").click(function () {
        deleteCell();
    })

    function filterCell(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            area: ['600px', '300px'],
            shadeClose: true,
            title: "电芯拦截",
            type: 2,
            content: "cellFilter.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                setTimeout(function () {
                    layui.layer.tips('点击此处返回列表', '.layui-layer-setwin .layui-layer-close', {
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

    $(".filterCell").bind("click", function () {
        filterCell();
    });

    function deleteCell(data) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['900px', '450px'],
            title: "<span style='font-size: 20px'>电芯作废(多个电芯逗号隔开(,))</span>",
            btn: ['提交', '取消'],
            type: 1,
            content: $('#deleteCell').html(),
            success: function (layero, index) {
                form.render();
            }, yes: function (index, layero) {
                layer.confirm('确定作废此批电芯吗？', {icon: 3, title: '提示信息'}, function (index) {
                    let cellArray = $('#cellArray').val();
                    if (cellArray.length < 1) {
                        layer.msg("当前未输入电芯信息，请输入电芯信息。")
                        return false;
                    }
                    let data = cellArray.split(",")
                    httputil.post({
                        url: common.fmsPath("/cell/cell_cancel_by_cell"),
                        data: JSON.stringify({
                            data: data
                        })
                    }, function (data) {
                        layer.alert("电芯作废成功", {icon: 6}, function (index) {

                        });
                    }, function (error) {
                    })
                });
            }
        })
    }

    /**
     * 取消拦截
     */
    $('.unfilterCell').bind("click", function () {
        unfilterCell();
    });

    function unfilterCell() {
        var idx = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['900px', '450px'],
            title: "取消电芯拦截",
            btn: ['提交', '取消'],
            type: 1,
            content: $('#unfilterCell').html(),
            success: function (layero, index) {
                form.render();
            }, yes: function (index, layero) {
                layer.confirm('确定取消拦截改电芯吗？', {icon: 3, title: '提示信息'}, function (index1) {
                    let cellArray = $('#cellArray').val();
                    if (cellArray.length < 1) {
                        layer.msg("当前未输入电芯信息，请输入电芯信息。")
                        return false;
                    }
                    httputil.post({
                        url: common.fmsPath("/cell/cell-unfilter"),
                        data: JSON.stringify({
                            data: cellArray
                        })
                    }, function (data) {
                        layer.alert("取消拦截成功", {icon: 6}, function (index) {
                              layer.close(index);
                        });
                    }, function (error) {
                    })
                });
            }
        })
    }

})
