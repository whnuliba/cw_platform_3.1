layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        table = layui.table;

    var pieData = [];
    var pieName = [];

    var lineNo = $(".lineNo").val();
    var bTime = $(".bTime").val();
    var eTime = $(".eTime").val();
    var isRetest = $(".isRetest").val();
    var processCode = $(".processCode").val();
    if (bTime.length > 0) {
        bTime = bTime + ":00:00";
    }
    if (eTime.length > 0) {
        eTime = eTime + ":00:00";
    }
    var tableIns = table.render({
        elem: "#NgParamList",
        url: common.fmsPath("/dailyefficiencystatisticsbydatetime/guest/getNgDts"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                for (let i = 0; i < reData.length; i++) {
                    let temp = {};
                    temp['name'] = reData[i].ngName;
                    temp['value'] = reData[i].total;
                    pieData[i] = temp;
                    pieName[i] = reData[i].ngName;
                }
                console.log(option)
                option.legend.data = pieName;
                option.series[0].data = pieData;
                var myChartPie2 = echarts.init(document.getElementById('myEcharsBar'));
                myChartPie2.setOption(option);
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
                var index = parent.layer.getFrameIndex(window.name);
                parent.layer.close(index);
            } else {
                layer.alert("请求失败" + res.data, {icon: 6});
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",

        where: {
            lineNo: lineNo,
            bTime: bTime,
            eTime: eTime,
            isRetest: isRetest,
            processCode: processCode
        },
        request: {
            pageName: 'current',
            limitName: 'pageSize'
        },
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        // toolbar:true,
        // defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
        //     title: '提示'
        //     ,layEvent: 'LAYTABLE_TIPS'
        //     ,icon: 'layui-icon-tips'
        // }],
        cols: [[
            {
                field: 'index', title: '序号', width: 60, align: "center", templet: function (d) {
                    return d.LAY_INDEX;
                }
            },
            {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
            {field: 'processName', title: '工序', width: 80, align: "center"},
            {field: 'cellState', title: '状态', width: 80, align: 'center'},
            {field: 'ngName', title: '不良原因', align: 'left'},
            {field: 'lineNo', title: '线体', width: 160, align: 'center'},
            {
                field: 'total', title: '合计', width: 80, align: 'right', templet: function (data) {
                    return "<span  style='color: red' >" + data.total + "</span>"
                }
            },
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , size: 'sm'
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        , limit: 24 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            where: {
                data: cellId
            }
        }, 'data')
    });


   /* var data = [{
        value: 3661,
        name: '<10w'
    }, {
        value: 5713,
        name: '10w-50w'
    }, {
        value: 9938,
        name: '50w-100w'
    }, {
        value: 17623,
        name: '100w-500w'
    }, {
        value: 3299,
        name: '>500w'
    }];*/


   let option = {
        backgroundColor: '#fff',
        title: {
            text: 'NG分布',
            subtext: processCode,
            x: 'center',
            y: 'center',
            textStyle: {
                fontWeight: 'normal',
                fontSize: 16
            }
        },
        tooltip: {
            show: true,
            trigger: 'item',
            formatter: "{b}: {c} ({d}%)"
        },
        legend: {
            orient: 'horizontal',
            top: '1%',
            data: []
        },
        series: [{
            type: 'pie',
            selectedMode: 'single',
            radius: ['25%', '58%'],
            color: ['#86D560', '#AF89D6', '#59ADF3', '#FF999A', '#FFCC67', '#9E87FF', '#73DDFF', '#FD866A'
                , '#F8456B'],
            label: {
                normal: {
                    position: 'inner',
                    formatter: '{d}%',
                    textStyle: {
                        color: '#fff',
                        fontWeight: 'bold',
                        fontSize: 14
                    }
                }
            },
            labelLine: {
                normal: {
                    show: false
                }
            },
            data: []
        }]
    };


})
