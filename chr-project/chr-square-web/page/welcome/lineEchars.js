const colorListLine = ['#9E87FF', '#73DDFF', '#fe9a8b', '#F56948', '#9E87FF'];
optionLine = {
    backgroundColor: '#fff',
 /*   title: {
        text: '数量统计',
        textStyle: {
            fontSize: 20,
            fontWeight: 'bold',
            // fontWeight: 400,
        },
        left: 'center',
    },*/
    legend: {
        icon: 'circle',
        left: '7%'
/*        top: '1%',
        right: '5%',*/
     /*   itemWidth: 6,
        itemGap: 20,
        textStyle: {
            fontWeight: 'bold',
            color: '#556677',
        },*/
    },
    toolbox: {
        feature: {
            dataZoom: {
                yAxisIndex: false
            },
            brush: {
                type: ['lineX', 'clear']
            }
        }
    },
    brush:{
        xAxisIndex: 'all',
        brushLink: 'all',
        outOfBrush: {
            colorAlpha: 0.1
        }
    },
    tooltip: {
        trigger: 'axis',
        axisPointer: {
            label: {
                show: true,
                backgroundColor: '#fff',
                color: '#556677',
                borderColor: 'rgba(0,0,0,0)',
                shadowColor: 'rgba(0,0,0,0)',
                shadowOffsetY: 0,
            },
            lineStyle: {
                width: 0,
            },
        },
        backgroundColor: '#fff',
        textStyle: {
            color: '#5c6c7c',
        },
        padding: [10, 10],
        extraCssText: 'box-shadow: 1px 0 2px 0 rgba(163,163,163,0.5)',
    },
    grid: {
        top: '20%',
        left: '7%',
    },
    dataZoom: [
        {
            type: 'inside',
            start: 0,
            end: 100
        }
    ],
    xAxis: [
        {
            type: 'category',
            data: ['2021/09/08', '2021/09/09', '2021/09/10', '2021/09/11', '2021/09/12', '2021/09/13', '2021/09/14'],
            axisLine: {
                lineStyle: {
                    color: '#DCE2E8',
                },
            },
            axisTick: {
                show: false,
            },
            axisLabel: {
                interval: 0,
                textStyle: {
                    fontWeight: 'bold',
                    color: '#556677',
                },
                fontSize: 12,
                // margin: 15,
            },
            axisPointer: {
                label: {
                    // padding: [0, 0, 10, 0],
                    // margin: 15,
                    fontSize: 12,
                    backgroundColor: {
                        type: 'linear',
                        x: 0,
                        y: 0,
                        x2: 0,
                        y2: 1,
                        colorStops: [
                            {
                                offset: 0,
                                color: '#fff', // 0% 处的颜色
                            },
                            {
                                offset: 0.86,
                                color: '#fff', // 0% 处的颜色
                            },
                            {
                                offset: 0.86,
                                color: '#33c0cd', // 0% 处的颜色
                            },
                            {
                                offset: 1,
                                color: '#33c0cd', // 100% 处的颜色
                            },
                        ],
                        global: false, // 缺省为 false
                    },
                },
            },
            boundaryGap: false,
        },
    ],
    yAxis: [
        {
            type: 'value',
            axisTick: {
                show: false,
            },
            axisLine: {
                show: true,
                lineStyle: {
                    color: '#DCE2E8',
                },
            },
            axisLabel: {
                textStyle: {
                    fontWeight: 'bold',
                    color: '#556677',
                },
            },
            splitLine: {
                show: false,
            },
        },
      /*  {
            type: 'value',
            position: 'right',
            axisTick: {
                show: false,
            },
            axisLabel: {
                textStyle: {
                    color: '#556677',
                },
                formatter: '{value}',
            },
            axisLine: {
                show: true,
                lineStyle: {
                    color: '#DCE2E8',
                },
            },
            splitLine: {
                show: false,
            },
        },*/
    ],
    series: [
        {
            name: 'NG1',
            type: 'line',
            data: [10, 10, 30, 12, 15, 3, 7],
            symbolSize: 1,
            symbol: 'circle',
            smooth: true,
            yAxisIndex: 0,
            showSymbol: false,
            lineStyle: {
                width: 5,
                color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [
                    {
                        offset: 0,
                        color: '#9effff',
                    },
                    {
                        offset: 1,
                        color: '#9E87FF',
                    },
                ]),
                shadowColor: 'rgba(158,135,255, 0.3)',
                shadowBlur: 10,
                shadowOffsetY: 20,
            },
            itemStyle: {
                normal: {
                    color: colorListLine[0],
                    borderColor: colorListLine[0],
                },
            },
        },
        {
            name: 'NG2',
            type: 'line',
            data: [5, 12, 11, 14, 25, 16, 10],
            symbolSize: 1,
            symbol: 'circle',
            smooth: true,
            yAxisIndex: 0,
            showSymbol: false,
            lineStyle: {
                width: 5,
                color: new echarts.graphic.LinearGradient(1, 1, 0, 0, [
                    {
                        offset: 0,
                        color: '#73DD39',
                    },
                    {
                        offset: 1,
                        color: '#73DDFF',
                    },
                ]),
                shadowColor: 'rgba(115,221,255, 0.3)',
                shadowBlur: 10,
                shadowOffsetY: 20,
            },
            itemStyle: {
                normal: {
                    color: colorListLine[1],
                    borderColor: colorListLine[1],
                },
            },
        },
        {
            name: 'NG3',
            type: 'line',
            data: [150, 120, 170, 140, 500, 160, 110],
            symbolSize: 1,
            // yAxisIndex: 1,
            symbol: 'circle',
            smooth: true,
            showSymbol: false,
            lineStyle: {
                width: 5,
                color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                    {
                        offset: 0,
                        color: '#fe9a',
                    },
                    {
                        offset: 1,
                        color: '#fe9a8b',
                    },
                ]),
                shadowColor: 'rgba(254,154,139, 0.3)',
                shadowBlur: 10,
                shadowOffsetY: 20,
            },
            itemStyle: {
                normal: {
                    color: colorListLine[2],
                    borderColor: colorListLine[2],
                },
            },
        },
    ],
};

/*
var myChart1 = echarts.init(document.getElementById('myEchars1'));
myChart1.setOption(optionLine);*/
