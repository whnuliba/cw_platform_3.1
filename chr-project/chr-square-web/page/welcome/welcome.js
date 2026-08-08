layui.use(['form', 'layer', 'table', 'laytpl', 'httputil', 'common', 'soulTable', 'laydate'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable = layui.soulTable,
        table = layui.table;
    setInterval(function () {
        initEchars();
    }, 30000)


    function initEchars() {
        httputil.postDaemon(
            {
                url: common.wcsPath("/dailyefficiencystatisticsbydayview/guest/getHomeAllData"),
                type: 'get'
            },
            function (data) {
                console.log(data)
                let dataCount = data['dataCount'];
                let barData = data['barData'];
                let processArray = data['processArray'];
                $('#A21NgNumber').html(dataCount['A21NgNumber']);
                $('#A21OkNumber').html(dataCount['A21OkNumber']);
                $('#A21Output').html(dataCount['A21Output']);
                $('#A22NgNumber').html(dataCount['A22NgNumber']);
                $('#A22OkNumber').html(dataCount['A22OkNumber']);
                $('#A22Output').html(dataCount['A22Output']);


            /*    let myChartData = Object.assign(option, {})
                myChartData.series[0].data = barData['A22NgData'];
                myChartData.series[1].data = barData['A22OkData'];
                myChartData.series[2].data = barData['A21NgData'];
                myChartData.series[3].data = barData['A21OkData'];
                myChartData.xAxis[0].data = processArray;
                var myChart = echarts.init(document.getElementById('myEchars'));
                myChart.setOption(myChartData);
                */

/*
                var myChartLine1 = echarts.init(document.getElementById('myEchars1'));
                myChartLine1.setOption(optionA22);*/

                optionA22.series[1].data = barData['A22NgData'];
                optionA22.series[0].data = barData['A22OkData'];
                optionA22.xAxis[0].data = processArray;
                var myChart = echarts.init(document.getElementById('myEchars'));
                myChart.setOption(optionA22);



                optionA21.series[1].data = barData['A21NgData'];
                optionA21.series[0].data = barData['A21OkData'];
                optionA21.xAxis[0].data = processArray;
                var myChartLine11 = echarts.init(document.getElementById('myEchars11'));
                myChartLine11.setOption(optionA21);

                let optionPieA22 = $.extend(optionPie, {});
                optionPieA22.series[0].data = data['pieData']['a22Pie'];
                optionPieA22.title.text = 'A22';
                var myChartPie = echarts.init(document.getElementById('myEcharsBar'));
                myChartPie.setOption(optionPieA22);

                let optionPieA21 = $.extend(optionPie, {});
                optionPieA21.series[0].data = data['pieData']['a21Pie'].length < 1
                    ? [
                        {name: '半成品库', value: 0},
                        {name:'常温分容库',value:0},
                        {name:'常温静置库',value:0},
                        {name:'高温化成库',value:0},
                        {name:'高温静置库',value:0}
                    ]
                    : data['pieData']['a21Pie'];
                optionPieA21.title.text = 'A21';
                var myChartPie1 = echarts.init(document.getElementById('myEcharsBar1'));
                myChartPie1.setOption(optionPieA21);


                var myChartPie2 = echarts.init(document.getElementById('myEcharsBar2'));
                myChartPie2.setOption(optionDashBoardEchars);
                var myChartPie3 = echarts.init(document.getElementById('myEcharsBar3'));
                myChartPie3.setOption(optionDashBoardEchars);

                window.onresize = function () {
                    myChart.resize();
                    myChartLine11.resize();
                    myChartPie1.resize();
                    myChartPie.resize();
                    myChartPie2.resize();
                    myChartPie3.resize();
                }
            },
            function () {

            })
    }

    initEchars();
})
