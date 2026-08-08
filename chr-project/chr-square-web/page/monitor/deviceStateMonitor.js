layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable','laydate'], function ()
{
    var index = 0;
    var dataMap = {};
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common
    var deviceState = {};

    var deivceNames = [];
    var deivceNos= [];
    initDevice();
    var myCharts = [];
    function initDevice(){
        httputil.post({url:common.fmsPath("/deviceinfo/getalldeviceinfo")},function(data){
            if(typeof data==="object"){
                $(data).each(function(i,da){
                    deivceNames.push(da.deviceName);
                    deivceNos.push(da.deviceNo);
                });
                for (var i = 0; i <deivceNames.length ; i++) {
                    var deviceName = deivceNames[i];
                    option.series[0].name = 0;
                    option.series[0].data[0].value =0;
                    option.series[0].data[1].value = 100;
                    var newOption = Object.assign({}, option);
                    var divD = '<div  style="box-shadow: 5px 5px 5px #888888;border-radius:20px;width: 200px;height: 260px;float: left;text-align: center;background:#e3fdf7;margin-right: 15px; margin-top: 15px;" >\n' +
                        '    <div style="width: 100%;height: 30px;float: left;line-height: 30px;font-weight: bold"><span id="myDeviceNoSpan'+i+'" ></span></div>\n' +
                        '    <div style="width: 100%;height: 200px;float: left" id="myEchars'+i+'" ></div>\n' +
                        '    <div style="width: 100%;height: 30px;float: left;line-height: 30px;font-weight: bold" id="myDeviceStateSpan'+i+'"></div>\n' +
                        '</div>';
                    $('#charsDiv').append(divD);
                    $('#myDeviceNoSpan' +i).html(deviceName);
                    var myChart = echarts.init(document.getElementById('myEchars'+i));
                    myChart.setOption(newOption);
                    myCharts.push(myChart);
                    myChart.on('dblclick',function(x){
                        // console.log(x);
                        // console.log(myChart);
                    })
                }
            }
        },function(data){
            layer.alert("类型初始化失败:"+data.data, { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }
    function stateColor(val){
        if(val==0) return "#FF9900"; //停机 黄色
        if(val==1) return "#008000"; //运行中 绿色
        if(val==2) return "#0066CC"; //待机 蓝色
        if(val==3) return "#999999";//维护  灰色
        if(val==4) return "#990000";//报警 红色
    }

    function stateDes(val)
    {
        if(val==0) return "停机"; //停机 黄色
        if(val==1) return "运行"; //运行中 绿色
        if(val==2) return "待机"; //待机 蓝色
        if(val==3) return "维护";//维护  灰色
        if(val==4) return "报警";//报警 红色
    }
    setInterval(function () {
        httputil.postDaemon({url:common.serverPath("/bus/monitor/deviceState/query/state"),
            data:JSON.stringify({data:deivceNos})},function(datas)
        {
            for (var i = 0; i <datas.length; i++)
            {
                var state = Number(datas[i].state);
                if(state == 4)
                {
                    var alarm = datas[i].alarm;
                    if(alarm.length >0)
                        alarm  = ":" + alarm;
                    if(deviceState[datas[i].device] == datas[i].state &&
                       deviceState[datas[i].device + 'aiarm'] === (stateDes(state) + alarm)){
                        let bodyS = document.getElementById("marquee"+i);
                        if(bodyS != null){
                            bodyS.stop();
                            bodyS.start();
                        }
                        continue;
                    }
                    deviceState[datas[i].device] = datas[i].state;
                    deviceState[datas[i].device + 'aiarm'] = stateDes(state) + alarm;
                    let marquee = '<marquee id="marquee'+i+'">' + stateDes(state) + alarm + '</marquee>'
                    $('#myDeviceStateSpan'+i).html(marquee);
                }else
                {
                    let spanHtml = '<span>' + stateDes(state)  + '</span>'
                    $('#myDeviceStateSpan'+i).html(spanHtml);
                }

                // console.log($('#myDeviceStateSpan'+i));
                // document.getElementById('#myDeviceStateSpan'+i).style.color="green";
                var option =Object.assign({}, myCharts[i].getOption());
                //var oee = Number(datas[i].oee);
                //var oeePer = Number(oee).toFixed(2);
                //oeePer = oeePer + "%";
                var oeePer = datas[i].oee;
                //console.log(oeePer);
                option.series[0].name = oeePer;
                option.series[0].data[0].value =100;
                option.series[0].data[1].value = 0;
                option.backgroundColor = stateColor(state);
                myCharts[i].setOption(option,true);
            }
        },function (err) {
            
        })
    },3000);

    var dataStyle = {
        normal: {
            label: {
                show: false
            },
            labelLine: {
                show: false
            },
            shadowBlur: 0,
            shadowColor: '#203665'
        }
    };
    option = {
        backgroundColor: "green",
        series: [{
            name: '第一个圆环',
            type: 'pie',
            clockWise: false,
            radius: [70, 80],
            itemStyle: dataStyle,
            hoverAnimation: false,
            data: [{
                value: 25,
                label: {
                    normal: {
                        formatter: function(params){
                            //console.log(params)
                            let testData = params.seriesName.split(",");
                            // console.log(testData);
                            let retrunMsg = "";
                            if (testData.length > 0 && testData[0] != undefined)
                            {
                                retrunMsg = "合格  "+testData[0]+" \n\n";
                            }
                            if(testData.length>1 && testData[1] != undefined)
                            {
                                retrunMsg+="NG  "+testData[1]+"";
                            }
                            //console.log(retrunMsg);
                            return retrunMsg;
                        },
                        position: 'center',
                        show: true,
                        textStyle: {
                            fontSize: '14',
                            fontWeight: 'normal',
                            color: '#fff',
                        }
                    }
                },
                itemStyle: {
                    normal: {
                        color: '#fff',
                        shadowColor: '#fff',
                        shadowBlur: 0
                    }
                }
            }, {
                value: 20,
                name: 'invisible',
                itemStyle: {
                    normal: {
                        color: '#cccbcd'
                    },
                    emphasis: {
                        color: '#cccbcd'
                    }
                }
            }]
        }]
    }
    // for (var i = 0; i < 4; i++) {
    //     option.series[0].name = '第' + i + '个图形,asdasda,dsgwe,dsgds';
    //     option.series[0].data[0].value = 100;
    //     option.series[0].data[1].value = 0;
    //     var newOption = Object.assign({}, option);
    //     var divD = '<div  style="box-shadow: 5px 5px 5px #888888;border-radius:20px;width: 200px;height: 260px;float: left;text-align: center;background:#e3fdf7;margin-right: 10px;" >\n' +
    //         '    <div style="width: 100%;height: 30px;float: left;line-height: 30px;font-weight: bold"><span>C012 | 汉城他</span></div>\n' +
    //         '    <div style="width: 100%;height: 200px;float: left" id="myEchars'+i+'" ></div>\n' +
    //         '    <div style="width: 100%;height: 30px;float: left;line-height: 30px;font-weight: bold"><span>10.2.104.86</span></div>\n' +
    //         '</div>';
    //     $('#charsDiv').append(divD);
    //     var myChart = echarts.init(document.getElementById('myEchars'+i));
    //     myChart.setOption(newOption);
    //     myChart.on('dblclick',function(x){
    //         console.log(x)
    //     })
    // }

})