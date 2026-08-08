layui.use(['form', 'layedit', 'laydate', 'form', 'layer', 'table', 'laytpl', 'httputil', 'common'], function () {
    var form = layui.form
        , layer = layui.layer
        , layedit = layui.layedit
        , $ = layui.jquery
        , httputil = layui.httputil
        , common = layui.common
        , table = layui.table
        , laydate = layui.laydate;
    var _tableIns;
    //日期
    laydate.render({
        elem: '#date'
    });
    laydate.render({
        elem: '#date1'
    });
    var pltList = [];
    var tableIns;
    var cellStates = [];
    httputil.postDaemon({
        url: common.fmsPath("/process/getall")
    }, function (data) {
        $(".processId").empty();
        $(".processId").append("<option value=''>当前工序</option>>")
        $(data).each(function (i, da) {
            $(".processId").append("<option value='" + da.id + "'>" + da.processName + "</option>>")
        });
        form.render('select');
    });
    httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
        cellStates = data;
        //初始查询条件
        $(".cellState").empty();
        $(".cellState").append("<option value=''>电芯状态</option>")
        $(cellStates).each(function (i, d) {
            $(".cellState").append("<option value='" + d.value + "'>" + d.name + "</option>")
        });
        form.render("select");
    }, function (err) {

    });
    $("#trayNo").bind("input propertychange", function (d) {
        //正在表达式判断托盘
        pltList.length = 0;
        var trayCode = $(this).val();
        if (trayCode.length == 10) {
            httputil.postDaemon({
                url: common.fmsPath("/plt/guest/get-plt_tray_no"),
                data: JSON.stringify({data: trayCode})
            }, function (data) {
                if (data == null || data.length == 0) {
                    layer.alert("当前托盘" + trayCode + "未定义，请检查", {icon: 6}, function (index) {
                        //关闭当前frame
                        layer.close(index);
                    });
                    return;
                }
                if (data.actId != null && data.actId != "") {
                    layer.alert("当前托盘" + trayCode + "已经存在组盘记录，请检查", {icon: 6}, function (index) {
                        //关闭当前frame
                        layer.close(index);
                    });
                    return;
                }
                var width = data.cellNumber;
                for (var i = 1; i <= width; i++) {
                    pltList.push({channel: i, cellState: 0, cellBarCode: ""});
                }
                tableIns = tableData();
            }, function (err) {

            });
        }
    });

    $('#dataParting').bind('click', function () {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['700px', '528px'],
            title: "数据分割",
            type: 1,
            btn: ['提交', '取消'],
            content: '<textarea id="textDemo" style="height: 410px;width: 98%" placeholder="回车隔开"></textarea>',
            success: function (layero, index) {

            },
            yes:function (indexs,layero) {
                let textDemo = layero.find('#textDemo').val().split("\n");
                for (let i = 0; i < textDemo.length; i++) {
                    if(i>= pltList.length){break;}
                    pltList[i]['cellBarCode'] = textDemo[i];
                }
                _tableIns.reload();
                layer.close(index)
            }
        })
    })

    $(document).keydown(function (event) {
        if (event.keyCode == 13) {
            for (let i = 0; i < 24; i++) {
                let flag = false;
                $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
                    if ($(this).find("input").length > 0) {
                        $(".layui-table").find('tr[data-index=' + (i + 1) + ']').find('td').click();
                        flag = true;
                    }
                });
                if (flag) {
                    break;
                }
            }
        }
    });

    form.on("submit(addCellBind)", function () {
        layer.confirm('你确定要提交手工绑盘信息吗', {icon: 3, title: '提示信息'}, function (index) {
            //hand-bind-cell
            var trayNo = $("#trayNo").val();
            var _pltList = [];
            $(pltList).each(function (i, d) {
                if (d.cellBarCode != null && d.cellBarCode != "" && d.cellBarCode.length != 24) {
                    layer.alert("电芯格式不正确" + d.cellBarCode, {icon: 6}, function (index) {
                        //关闭当前frame
                        layer.close(index);
                    });
                }
                if (d.cellBarCode != null && d.cellBarCode != "" && d.cellBarCode.length == 24) {
                    console.log(d)
                    _pltList.push(d);
                }
            });
            var cellState = $(".cellState").val();
            var processId = $(".processId").val();
            if (cellState == "" || cellState == null
                || processId == "" || processId == null
                || trayNo == "" || trayNo == null) {
                layer.alert("输入参数不能为空", {icon: 6}, function (index) {
                    //关闭当前frame
                    layer.close(index);
                });
                return;
            }

            var req = {trayNo: trayNo, processId: processId, cellState: cellState, cells: _pltList}
            httputil.post({
                url: common.fmsPath("/plt/hand-bind-cell"),
                data: JSON.stringify({data: req})
            }, function (data) {
                parent.location.reload();
            }, function (err) {

            });
            layer.close(index);
        });
        return false;
    });

    function tableData() {
         _tableIns = table.render({
            elem: "#createCellList",
            data: pltList,
            cols: [[
                {field: 'channel', fixed: 'left', title: '通道', width: 60, align: "center"},
                {field: 'cellBarCode', title: '电芯条码', minWidth: 200, edit: true, fixed: 'right', align: "left"}
            ]]
            // , skin: 'row' //表格风格
            , even: true
            , page: false //是否显示分页
            , size: 'sm'
            , limit: 100
        });
        return _tableIns;
    }
});