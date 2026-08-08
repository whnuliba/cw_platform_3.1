layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
        laydate = layui.laydate,
        table = layui.table;
    var d = new Date();
    var min = d.getMinutes()
    d.setMinutes(min - 1440, 0, 0);
    laydate.render({
        elem: '#bTime',
        value: d,
        format: 'yyyy-MM-dd HH',
        type: 'datetime',
        change: function (value, date, endDate) {
            console.log(value); //得到日期生成的值，如：2017-08-18
            console.log(date); //得到日期时间对象：{year: 2017, month: 8, date: 18, hours: 0, minutes: 0, seconds: 0}
            console.log(endDate); //得结束的日期时间对象，开启范围选择（range: true）才会返回。对象成员同上。
        } ,ready: function(date){
            console.log(date); //得到初始的日期时间对象：{year: 2017, month: 8, date: 18, hours: 0, minutes: 0, seconds: 0}
        }
    });
    d.setMinutes(min + 10, 0, 0);
    laydate.render({
        elem: '#eTime',
        type: 'datetime',
        format: 'yyyy-MM-dd HH',
        value: new Date()
    });

    httputil.post({
        url: common.fmsPath("/line/guest/all")
    }, function (data) {
        $(".lineId").empty();
        $(data).each(function (i, da) {
            $(".lineId").append("<option value='" + da.lineNo + "'>" + da.lineNo + "</option>>")
        });
        form.render('select');
    });
    var tableIns;
    // var cellStates = [];
    // httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
    //     cellStates = data;
    // }, function (err) {
    // });
    var initTable = false;
    var tableIns = table.render({
        elem: "#processList",
        // url:  common.fmsPath("/process/list"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                return {
                    "count": 0,
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝" + res.data, {icon: 6});
            } else if (res.code == 402) {
                common.reloadLoginPage();
            } else if (res.code == 500) {
                layer.alert(res.data)
            } else {
                layer.alert("请求失败" + res.data, {icon: 6});
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        loading: false,
        contentType: "application/json",
        toolbar: true,
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            , layEvent: 'LAYTABLE_TIPS'
            , icon: 'layui-icon-tips'
        }],
        cols: [[
            {
                field: 'index', title: '序号', width: 80, templet: function (d) {
                    return d.LAY_INDEX;
                }
            },
            {field: 'lineNo', hide: true, title: '线体', align: "center"},
            {field: 'lineName', title: '线体名称', align: 'center'},
            {field: 'processCode', title: '工序编码', align: "center"},
            {field: 'processName', title: '工序', align: 'left'},
            {field: 'okIncrease', title: '合格数量', align: 'right'},
            {
                field: 'ngincrease', title: 'NG数量', align: 'right', event: 'ng', templet: function (data) {
                    return "<a href='#' style='color: red' >" + data.ngincrease + "</a>"
                }
            },
            {field: 'allIncrease', title: '总量', align: 'right'},
            {field: 'okReIncrease', title: '复OK', align: 'right'},
            {
                field: 'ngreIncrease', title: '复NG', event: 'reNg', align: 'right', templet: function (data) {
                    return "<a href='#' style='color: red' >" + data.ngreIncrease + "</a>"
                }
            },
            {field: 'reIncrease', title: '总复测', align: 'right'},
            {
                field: 'rejectRatio', title: '不良率', align: 'right', templet: function (data) {
                    return ((data.rejectRatio * 100).toFixed(2)) + '%';
                }
            },
        ]]
        , even: true
        , page: false //是否显示分页
        , limits: [10, 15, 20]
        , size: 'sm'
        , limit: 100 //每页默认显示的数量
    });


    tableIns.reload();
    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var lineId = $(".lineId").val();
        var bTime = $(".bTime").val();
        var eTime = $(".eTime").val();
        var lineNo = $(".lineId").val();
        // if ( cellTypeName!= '' || cellType!='') {
        if(bTime.length > 0){
            bTime = bTime + ":00:00";
        }else {
            layer.alert('请选择开始时间、时间以小时为单位！');
            return;
        }
        if(eTime.length > 0){
            eTime = eTime + ":00:00";
        }else {
            layer.alert('请选择结束时间、时间以小时为单位！');
            return;
        }if(lineNo.length < 0){
            layer.alert('请选择线体！');
            return;
        }
        tableIns.reload({
            where: {
                lineId: lineId, bTime: bTime, eTime: eTime, lineNo: lineNo
            },
            url: common.fmsPath("/dailyefficiencystatisticsbydatetime/guest/getDailyEfficiencyStatisticsByDateTime")
        }, 'data')
    });

    //添加用户
    function addProcessInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加工序",
            type: 2,
            content: "processAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".processCode").val(edit.processCode);
                    body.find(".processName").val(edit.processName);
                    body.find(".useState").val(edit.useState);
                    body.find(".template").val(edit.template);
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

    function openNgParam(data, state) {
        let name = state == 0 ? 'NG分布' : '复测NG分布';
        var bTime = $(".bTime").val();
        var eTime = $(".eTime").val();
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "<span >当前工序：" + data.processName + "-" + name + " 时间区间：" + bTime + "至" + eTime + "</span>",
            type: 2,
            content: "NgParam.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                var lineNo = $(".lineId").val();
                body.find(".lineNo").val(lineNo);
                body.find(".bTime").val(bTime);
                body.find(".eTime").val(eTime);
                body.find(".isRetest").val(state);
                body.find(".processCode").val(data.processCode);
                form.render();
            }
        })
        layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }

    function ng(data) {
        openNgParam(data, 0);
    }

    function reNg(data) {
        openNgParam(data, 1);
    }

    $(".addNews_btn").click(function () {
        addProcessInfo();
    })
    //批量删除
    $(".delAll_btn").click(function () {
        $(".layui-input").val("");
    })
    //列表操作
    table.on('tool(processList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addProcessInfo(data);
        } else if (layEvent === 'ng') {
            ng(data);
        } else if (layEvent === 'reNg') {
            reNg(data);
        } else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此电芯型号吗？', {icon: 3, title: '提示信息'}, function (index) {
                httputil.post({
                    url: common.fmsPath("/process/del"),
                    data: JSON.stringify({data: data.id})
                }, function (data) {
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
    });

})
