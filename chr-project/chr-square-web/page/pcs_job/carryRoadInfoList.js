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
        elem: "#carryRoadInfoList",
        id: 'carryRoadInfoList',
        url: common.wcsPath("/JobData/guest/GetCarryRoad"),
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
        cols: [
            [
                {title: '路径', align: 'left', colspan: 12},
                {title: '事件触发', align: 'left', colspan: 6},
                {title: '起点', align: 'left', colspan: 6},
                {title: '终点', align: 'left', colspan: 7}
            ],
            [
                // {field:'index', title: '序号',rowspan: 2 , width: 80, templet: function(d) {
                //         return d.LAY_INDEX;
                //     }},
                {field: 'RoadId', title: 'RoadId', hide: true, minWidth: 100, align: "center"},
                // { field: 'taskGroupId', title: 'taskGroupId',rowspan: 2 ,hide:true, minWidth: 100, align: "center" },
                {
                    field: 'SortNum', title: '状态', align: 'center', width: 60, templet: function (data) {
                        return data['UseState'] == 1 ? "<i class='layui-icon' style='color: green'>&#xe617;</i>" : "<i class='layui-icon' style='color: red'>&#xe617;</i>";
                    }
                },
                {field: 'SortNum', title: '序号', align: 'center', width: 60},
                {field: 'RoadCode', title: '路径代码', align: 'center', width: 80},
                {field: 'RoadName', title: '路径名称', align: 'left', width: 340},
                {field: 'PltCateName', title: '托盘类型', align: 'left', width: 100},
                {
                    field: 'PltFunc', title: '托盘功能', align: 'left', width: 100, templet: function (data) {
                        return constPcs.GetName(data['PltFunc'], "GetPltFunc");
                    }
                },
                {field: 'MatlCateName', title: '物料类别', width: 100, align: 'left'},
                {
                    field: 'CarryType', title: '搬运类型', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['CarryType'], "GetCarryType");
                    }
                },
                {field: 'CacheCount', title: '缓存数量', align: 'center', width: 80},
                {field: 'CarryPriority', title: '搬运顺序', align: 'center', width: 80},
                {
                    field: 'UseState', title: '有效标识', align: 'center', width: 80, templet: function (data) {
                        return constPcs.GetName(data['UseState'], "GetUseState");
                    }
                },
                {field: 'CreateTaskBefore', title: '创建之前', width: 150, align: 'left'},
                {field: 'CreateTaskAfter', title: '创建之后', width: 150, align: 'left'},
                {field: 'FinishTaskBefore', title: '下达之前', width: 150, align: 'left'},
                {field: 'FinishTaskAfter', title: '下达之后', width: 150, align: 'left'},
                {field: 'PostTaskBefore', title: '完成之前', width: 150, align: 'left'},
                {field: 'PostTaskAfter', title: '完成之后', width: 150, align: 'left'},

                {
                    field: 'FromLocType', title: '位置类型', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['ToLocType'], "GetLocType");
                    }
                },
                {field: 'FromLocName', title: '起始位置', width: 150, align: 'left'},
                {field: 'FromLocFinder', title: '查找策略', width: 400, align: 'left'},
                {
                    field: 'FromMatlState', title: '电池状态', width: 165, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['FromMatlState'], "GetMatlState");
                    }
                },
                {
                    field: 'FromCodeState', title: '扫码状态', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['FromCodeState'], "GetCodeState");
                    }
                },
                {
                    field: 'FromMesState', title: '接口状态', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['FromMesState'], "GetMesState");
                    }
                },

                {
                    field: 'ToLocType', title: '位置类型', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['ToLocType'], "GetLocType");
                    }
                },
                {field: 'ToLocName', title: '到达位置', width: 150, align: 'left'},
                {field: 'ToLocFinder', title: '查找策略', width: 400, align: 'left'},
                {
                    field: 'ToMatlState', title: '电池状态', width: 165, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['ToMatlState'], "GetMatlState");
                    }
                },
                {
                    field: 'ToCodeState', title: '扫码状态', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['ToCodeState'], "GetCodeState");
                    }
                },
                {
                    field: 'ToMesState', title: '接口状态', width: 150, align: 'left', templet: function (data) {
                        return constPcs.GetName(data['ToMesState'], "GetMesState");
                    }
                },
                {title: '操作', minWidth: 175, templet: '#carryRoadInfoListBar', fixed: "right", align: "center"}
            ]
        ]
        // , skin: 'row' //表格风格
        // , size:'sm'
        // , height: 'full-20'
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
        var RoadCode = $(".RoadCode").val();
        var RoadName = $(".RoadName").val();
        var UseState = $(".UseState").val();
        var CarryType = $(".CarryType").val();

        var data =
            {
                requestData: {
                    roadCode: RoadCode,
                    roadName: RoadName,
                    useState: UseState,
                    carryType: CarryType
                }
            };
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
        $(".UseState option:first").prop("selected", 'selected');
        $(".CarryType option:first").prop("selected", 'selected');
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
        /*     //layui.layer.full(index);
             window.sessionStorage.setItem("index", index);
             //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
             $(window).on("resize", function () {
                 layui.layer.full(window.sessionStorage.getItem("index"));
             })*/
    }

    function stateUpdate(edit, divName, url) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: '400px',
            title: "状态变更",
            type: 2,
            btn: ['提交', '取消'],
            content: "funcUpdeteState.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".JobId").val(edit.RoadId);
                    body.find("#" + divName).css("display", "none");
                    body.find("#PostUrl").val(url);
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
    table.on('tool(carryRoadInfoList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'stateUpdate') { //编辑
            stateUpdate(data, 'cacheCountDiv', "UpdateRoadUseState");
        } else if (layEvent === 'countUpdate') {
            stateUpdate(data, 'stateUpdate', "UpdateRoadCacheCount");
        }
    });

    var constPcsArray = constPcs.GetArray();
    for (var i = 0; i < constPcsArray['GetCarryType'].length; i++) {
        $('#CarryType').append('<option value=' + constPcsArray['GetCarryType'][i]['Id'] + '>' + constPcsArray['GetCarryType'][i]['Name'] + '</option>')
    }
    form.render();
})