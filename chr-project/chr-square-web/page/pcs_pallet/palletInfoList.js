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

    var GetLocType;
    httputil.post({
        url: common.wcsPath("/Const/guest/GetLocType"),
        async: false
        // data: JSON.stringify({data:data.field})
    }, function (data) {
        GetLocType = data;
    }, function (err) {
    });

    function GetLocType(id) {
        for (var i = 0; i < GetLocType.length; i++) {
            if (GetLocType[i]['Id'] === id) {
                return useState[i]['Name'];
            }
        }
        return id;
    }

    var tableIns = table.render({
        elem: "#palletInfoList",
        id: 'palletInfoList',
        url: common.wcsPath("/Pallet/guest/GetPalletInfo"),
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
            } else if (res.code == 500) {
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
            /*    {field:'index', title: '序号',rowspan: 2 , width: 80, templet: function(d) {
                        return d.LAY_INDEX;
                    }},*/
            {field: 'JobId', title: 'JobId', rowspan: 2, hide: true, minWidth: 100, align: "center"},
            {field: 'TimeId', title: 'TimeId', rowspan: 2, hide: true, minWidth: 100, align: "center"},
            // { field: 'taskGroupId', title: 'taskGroupId',rowspan: 2 ,hide:true, minWidth: 100, align: "center" },
            {field: 'PltCode', title: '托盘条码', align: 'center', width: 105},
            {field: 'PltCtrlCode', title: '托盘编号', align: 'center', width: 80},

            {field: 'PltCateName', title: '托盘类型', align: 'center', width: 100},
            {field: 'MatlCateName', title: '物料类别', align: 'center', width: 80},
            {
                field: 'LocType', title: '位置类型', align: 'left', width: 80, templet: function (data) {
                    return constPcs.GetName(data['LocType'], "GetLocType");
                }
            },

            {field: 'LocName', title: '当前位置', align: 'left', width: 200},

            {
                field: 'CarryState', title: '搬运状态', align: 'left', width: 100, templet: function (data) {
                    return constPcs.GetName(data['CarryState'], "GetPltCarryState");
                }
            },
            {
                field: 'MatlState', title: '电池状态', align: 'left', width: 200, templet: function (data) {
                    return constPcs.GetName(data['MatlState'], "GetMatlState");
                }
            },
            {
                field: 'PltLoadState', title: '装载状态', align: 'center', width: 80, templet: function (data) {
                    return constPcs.GetName(data['PltLoadState'], "GetPltLoadState");
                }
            },
            {
                field: 'CodeState', title: '扫码状态', align: 'left', width: 200, templet: function (data) {
                    return constPcs.GetName(data['CodeState'], "GetCodeState");
                }
            },
            {
                field: 'MesState', title: '接口状态', align: 'left', width: 150, templet: function (data) {
                    return constPcs.GetName(data['MesState'], "GetMesState");
                }
            },
            {field: 'PltErrorState', title: '异常状态', align: 'center', width: 100, hide: true},
            {field: 'PltDirState', title: '托盘方向', align: 'center', width: 100},

            {
                field: 'TaskTime', title: '任务时间', align: 'center', width: 145
            },
            {field: 'CarryTime', title: '搬运时间', align: 'center', width: 145},
            {field: 'ReadyTime', title: '到位时间', align: 'center', width: 145},
            {field: 'FinishTime', title: '静置完成时间', align: 'center', width: 145},
            {field: 'Count1', title: '全容量标记', align: 'left', hide: true},
            {field: 'Count2', title: '复测标记', align: 'left', width: 170},
            {field: 'WareName', title: '仓库', align: 'left', width: 170},
            {field: 'LaneName', title: '巷道', align: 'left', width: 170},
            {field: 'AreaName', title: '站台组/货区', align: 'left', width: 170},
            // {title: '操作', width: 400, templet: '#palletInfoListBar', fixed: "right", align: "center"}
        ]]
        // , skin: 'row' //表格风格
        // , size:'sm'
        , size: 'sm'
        , even: true
        // , height: 'full-130'
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit: 15 //每页默认显示的数量
        , done: function (res, curr, count) {
            soulTable.render(this);
            $(".layui-table-main tr").each(function (index, val) {
                $($(".layui-table-fixed-l .layui-table-body tbody tr")[index]).height($(val).height());
                $($(".layui-table-fixed-r .layui-table-body tbody tr")[index]).height($(val).height());
            });
        }
    });

    function getWhere() {
        var PltCode = $(".PltCode").val();
        var PltCtrlCode = $(".PltCtrlCode").val();
        var PltCateName = $(".PltCateName").val();
        var LocType = $(".LocType").val();
        var CarryState = $(".CarryState").val();
        var PltLoadState = $(".PltLoadState").val();
        var MatlState = $(".MatlState").val();
        var data =
            {
                requestData: {
                    pltCode: PltCode,
                    pltCtrlCode: PltCtrlCode,
                    pltCateName: PltCateName,
                    locType: LocType,
                    carryState: CarryState,
                    pltLoadState: PltLoadState,
                    matlState: MatlState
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
        $(".LocType option:first").prop("selected", 'selected');
        $(".CarryState option:first").prop("selected", 'selected');
        $(".PltLoadState option:first").prop("selected", 'selected');
        $(".MatlState option:first").prop("selected", 'selected');
    })

    function carryJobItemInfoList(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1366px', '768px'],
            title: "子任务明细",
            type: 2,
            content: "carryJobDetailInfoList.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".JobId").val(edit.JobId);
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

    function stateUpdate(edit, url) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['700px', '400px'],
            // area: ['1366px', '500px'],
            title: "状态变更,托盘编号为：[" + edit.PltCode + "]",
            btn: ['提交', '取消'],
            type: 2,
            content: "pcsPalletUpdeteState.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".pltId").val(edit.PltId);
                    body.find("#PostUrl").val(url);
                    displayNoneOrBlock(url, body);
                    form.render();
                }
            }, yes: function (index, layero) {
                var iframeWin = window[layero.find('iframe')[0]['name']];//得到iframe页的窗口对象
                /**提交变更请求*/
                iframeWin.updateUseState();
            }
        })
    }

    function displayNoneOrBlock(url, body) {
        var constArray = constPcs.GetArray();
        if (url === 'UpdateLoc') {
            body.find("#locCodeDiv").css("display", "block");
            body.find("#pltDirDiv").css("display", "block");
            for (var i = 0; i < constArray['GetDirState'].length; i++) {
                body.find("#pltDir").append("<option value='" + constArray['GetDirState'][i]['Id'] + "'>" + constArray['GetDirState'][i]['Name'] + "</option>")
            }
        } else if (url === 'UpdateMatlState') {
            body.find("#matlStateDiv").css("display", "block");
            body.find("#carryStateDiv").css("display", "block");
            body.find("#matlCateIdDiv").css("display", "block");

            httputil.postDaemon({
                url: common.wcsPath("/Cache/guest/GetMatlCate"),
                // data: JSON.stringify({data:data.field})
                async: false
            }, function (data) {
                for (var i = 0; i < data.length; i++) {
                    body.find("#matlCateId").append("<option value='" + data[i]['MatlCateId'] + "'>" + data[i]['MatlCateName'] + "</option>");
                }
                form.render();
            }, function (err) {
            });


            for (var i = 0; i < constArray['GetPltCarryState'].length; i++) {
                body.find("#carryState").append("<option value='" + constArray['GetPltCarryState'][i]['Id'] + "'>" + constArray['GetPltCarryState'][i]['Name'] + "</option>")
            }
            for (var i = 0; i < constArray['GetMatlState'].length; i++) {
                body.find("#matlState").append("<option value='" + constArray['GetMatlState'][i]['Id'] + "'>" + constArray['GetMatlState'][i]['Name'] + "</option>")
            }
        } else if (url === 'UpdateCodeState') {
            body.find("#codeStateDiv").css("display", "block");
            for (var i = 0; i < constArray['GetCodeState'].length; i++) {
                body.find("#codeState").append("<option value='" + constArray['GetCodeState'][i]['Id'] + "'>" + constArray['GetCodeState'][i]['Name'] + "</option>")
            }
        } else if (url === 'UpdateInterfaceState') {
            body.find("#interfaceStateDiv").css("display", "block");
            for (var i = 0; i < constArray['GetMesState'].length; i++) {
                body.find("#interfaceState").append("<option value='" + constArray['GetMesState'][i]['Id'] + "'>" + constArray['GetMesState'][i]['Name'] + "</option>")
            }
        }
    }

    var onNum = {};
    table.on('row(palletInfoList)', function (obj, x, y) {
        let count = onNum[obj.data.PltId] == undefined ? 1 : parseInt(onNum[obj.data.PltId]) + 1;
        if (count == 2) {
            onNum = {};
            var index = layui.layer.open({
                area: ['300px', '300px'],
                // area: ['1366px', '500px'],
                title: "操作选择",
                type: 1,
                content: $('#palletInfoListBar').html(),
                success: function (layero, index) {
                    let data = obj.data;
                    layero.find("a").bind('click',function(){
                       let id = $(this).attr('id');
                        if (id === 'UpdateLoc') { //编辑
                            stateUpdate(data, "UpdateLoc");
                        } else if (id === 'UpdateMatlState') {
                            stateUpdate(data, "UpdateMatlState");
                        } else if (id === 'UpdateCodeState') {
                            stateUpdate(data, "UpdateCodeState");
                        } else if (id === 'UpdateInterfaceState') {
                            stateUpdate(data, "UpdateInterfaceState");
                        }
                    })
                    form.render();
                }
            })
        } else {
            // layer.msg("当前点击行为托盘条码为[" + obj.data.PltCode + "]  再次点击当前行，弹出操作组件！");
            onNum = {};
            onNum[obj.data.PltId] = count;
            setTimeout(function(){
                onNum = {};
            },500)
        }
    });


    var constPcsArray = constPcs.GetArray();
    for (var i = 0; i < constPcsArray['GetLocType'].length; i++) {
        $('#LocType').append('<option value=' + constPcsArray['GetLocType'][i]['Id'] + '>' + constPcsArray['GetLocType'][i]['Name'] + '</option>')
    }
    for (var i = 0; i < constPcsArray['GetPltCarryState'].length; i++) {
        $('#CarryState').append('<option value=' + constPcsArray['GetPltCarryState'][i]['Id'] + '>' + constPcsArray['GetPltCarryState'][i]['Name'] + '</option>')
    }
    for (var i = 0; i < constPcsArray['GetPltLoadState'].length; i++) {
        $('#PltLoadState').append('<option value=' + constPcsArray['GetPltLoadState'][i]['Id'] + '>' + constPcsArray['GetPltLoadState'][i]['Name'] + '</option>')
    }
    for (var i = 0; i < constPcsArray['GetMatlState'].length; i++) {
        $('#MatlState').append('<option value=' + constPcsArray['GetMatlState'][i]['Id'] + '>' + constPcsArray['GetMatlState'][i]['Name'] + '</option>')
    }
    form.render();
})