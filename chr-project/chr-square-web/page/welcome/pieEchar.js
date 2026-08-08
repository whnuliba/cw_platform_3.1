var uploadedDataURL = "/asset/get/s/data-1559121268278-ozjd-lXoz.png";

var uploadedDataURL = "/asset/get/s/data-1559121263841-UC5w7mTJ9.png";

var uploadedDataURL = "/asset/get/s/data-1559121259198-sxyPSimU9.png";

var uploadedDataURL = "/asset/get/s/data-1559121254241-xj5JAIBzC.png";

var uploadedDataURL = "/asset/get/s/data-1559121249274-QxHDAdQGy.png";

var  colorList=['#afa3f5', '#00d488', '#3feed4', '#3bafff', '#f1bb4c', "rgba(250,250,250,0.5)"];
var sportsIcon = {
    'a':'/asset/get/s/data-1559121268278-ozjd-lXoz.png',
    'b':'/asset/get/s/data-1559121263841-UC5w7mTJ9.png',
    'c':'/asset/get/s/data-1559121259198-sxyPSimU9.png',
    'd':'/asset/get/s/data-1559121254241-xj5JAIBzC.png',
    'e':'/asset/get/s/data-1559121249274-QxHDAdQGy.png',
};
optionPie = {
    title: {
        text: 'A22',
        // subtext: '总库存',
        x: 'center',
        y: 'center',
        textStyle: {
            fontSize:20,
            fontWeight:'normal',
            color: ['#333']
        },
        subtextStyle: {
            color: '#666',
            fontSize: 16
        },
    },
    grid: {
        bottom: 150,
        left: 0,
        right: '10%'
    },
    legend: {
        show:false,
        orient: 'vertical',
        top: "middle",
        right: "5%",
        textStyle: {
            color: '#f2f2f2',
            fontSize: 15,
        },
        icon: 'roundRect'
    },
    series: [
        // 主要展示层的
        {
            radius: ['25%', '51%'],
            center: ['50%', '50%'],
            type: 'pie',
            itemStyle: {
                normal: {
                    color: function(params) {
                        return colorList[params.dataIndex]
                    }
                }
            },
            labelLine: {
                normal: {
                    show: true,
                    length: 15,
                    length2: 120,
                    lineStyle: {
                        color: '#d3d3d3'
                    },
                    align: 'right'
                },
                color: "#000",
                emphasis: {
                    show: true
                }
            },
            label:{
                normal:{
                    formatter: function(params){
                        var str = '';
                        switch(params.name){
                            case '半成品库':str = '{a|}\n{nameStyle|半成品库 }'+'{rate|'+params.value+'}';break;
                            case '常温分容库':str = '{b|}\n{nameStyle|常温分容库}'+'{rate|'+params.value+'}';break;
                            case '常温静置库':str = '{c|}\n{nameStyle|常温静置库 }'+'{rate|'+params.value+'}';break;
                            case '高温化成库':str = '{d|}\n{nameStyle|高温化成库 }'+'{rate|'+params.value+'}';break;
                            case '高温静置库':str = '{e|}\n{nameStyle|高温静置库 }'+'{rate|'+params.value+'}';break;
                        }
                        return str
                    },
                    padding: [0, -130],
                    height: 130,
                    rich: {
                        a: {
                            width:38,
                            height:38,
                            lineHeight: 50,
                            align: 'left'
                        },
                        b: {
                            width:29,
                            height:40,
                            lineHeight: 50,
                            // backgroundColor: {
                            //     image: sportsIcon.d
                            // },
                            align: 'left'
                        },
                        c: {
                            width:34,
                            height:33,
                            lineHeight: 50,
                            // backgroundColor: {
                            //     image: sportsIcon.c
                            // },
                            align: 'left'
                        },
                        d: {
                            width:34,
                            height:44,
                            lineHeight: 50,
                            // backgroundColor: {
                            //     image: sportsIcon.b
                            // },
                            align: 'left'
                        },
                        e: {
                            width:38,
                            height:30,
                            lineHeight: 50,
                            // backgroundColor: {
                            //     image: sportsIcon.a
                            // },
                            align: 'left'
                        },
                        nameStyle: {
                            fontSize: 14,
                            color: "#555",
                            align: 'left'
                        },
                        rate: {
                            fontSize: 15,
                            color: "#1ab4b8",
                            align: 'left'
                        }
                    }
                }
            },
            data: [
                {
                    value:0,
                    name:'半成品库',
                },
                {value:0, name:'常温分容库'},
                {value:0, name:'常温静置库'},
                {value:0, name:'高温化成库'},

                {value:0, name:'高温静置库'}],
        },
        // 边框的设置
        {
            radius: ['47%', '51%'],
            center: ['50%', '50%'],
            type: 'pie',
            label: {
                normal: {
                    show: false
                },
                emphasis: {
                    show: false
                }
            },
            labelLine: {
                normal: {
                    show: false
                },
                emphasis: {
                    show: false
                }
            },
            animation: false,
            tooltip: {
                show: false
            },
            itemStyle: {
                normal: {
                    color:'rgba(250,250,250,0.5)'
                }
            },
            data: [{
                value: 1,
            }],
        }
    ]
};