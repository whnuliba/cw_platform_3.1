layui.use(['form','layer','httputil','common',],function(){
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil=layui.httputil,
        layers = parent.layer === undefined ? layui.layer : top.layer,
        common=layui.common;

    var col =12;
    var mylayer = 10;
    var row = 7;
    var rackCode = [];
    //电芯详细
    function cellDts(id) {
        var rackCodes = id.split("_");
        var rackCode = id;
        if(rackCodes.length==2)
            rackCode  = rackCodes[1];
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area: ['1466px', '768px'],
            title: "工步数据:位置【"+rackCode+"】",
            type: 2,
            content: "chargeDataList.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                body.find(".cellId").val(id)
            }
        })
        //layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }

    $('body').on('keyup',function(e){
        //我这里是监控空格和回车键
        if(e.keyCode == 27)
        {
            $('.layui-layer-close1').click();
        }
    });

    function showShade(boxState){
        console.log(boxState);
    }
    //获取排列层的函数
    function getRackCode(r,c,l){
        var code ="";
        if(r<10) code+="0"+r;
        else if(r>=10) code+=r;

        if(c<10) code+="00"+c;
        else if(c>=10) code+="0"+c;

        if(l<10) code+="0"+l;
        else if(l>=10) code+=l;
        return code;
    }
    $(".monitor-left").empty();
    for(var i = 0;i<=mylayer;i++){
        var rowDiv ;
        if(i==0)
             rowDiv = $("<div class='monitor-row-header monitor-row-"+i+"'></div>");
        else
            rowDiv=$("<div class='monitor-row monitor-row-"+i+"'></div>");
        for(var j = 0;j<=col;j++){
            if(i==0){
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-header monitor-top-left-scale'><span>"+j+"</span></div>")
                else
                    $(rowDiv).append("<div class='monitor-data monitor-row-col-header monitor-top-right-scale'><span>"+j+"</span></div>")
            }
            else{
                if(j==0)
                    $(rowDiv).append("<div  class='monitor-data-1 monitor-row-col-main  monitor-col-scale'><span>"+i+"</span></div>")
                else{
                    rackCode.push(getRackCode(row,j,i));
                    var content=$("<div  class='blockDts monitor-data monitor-row-col-main  monitor-row-col monitor-row-"+i+"-"+j+"' id='rack_"+getRackCode(row,j,i)+"'></div>");
                    // var svg1="<div id='rack_ru_"+getRackCode(row,j,i)+"' title='运行状态' class='monitor-icon my-monitor-icon '><svg t='1631691362068' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2502' width='20' height='20'><path d='M512 512m-448 0a448 448 0 1 0 896 0 448 448 0 1 0-896 0Z' p-id='2503' fill='red'></path></svg></div>";
                    // var svg2="<div  id='rack_au_"+getRackCode(row,j,i)+"' title='自动状态' class='monitor-icon my-monitor-icon '><svg t='1631708741812' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2237' width='20' height='20'><path d='M512 6.4C505.6 0 492.8 0 480 0s-25.6 0-32 6.4c-12.8 6.4-19.2 19.2-25.6 25.6L6.4 761.6c-12.8 19.2-12.8 44.8 0 64 6.4 12.8 12.8 12.8 25.6 19.2s19.2 6.4 32 6.4h819.2c12.8 0 25.6 0 32-6.4 12.8-6.4 19.2-12.8 25.6-19.2 12.8-19.2 12.8-44.8 0-64L537.6 32C531.2 25.6 524.8 12.8 512 6.4z' fill='red' p-id='2238'></path></svg></div>"
                    // //var svg2="<div id='rack_au_"+getRackCode(row,j,i)+"' title='自动状态' class='monitor-icon my-monitor-icon '><svg t='1631691362068' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2502' width='20' height='20'><path d='M512 512m-448 0a448 448 0 1 0 896 0 448 448 0 1 0-896 0Z' p-id='2503' fill='red'></path></svg></div>";
                    // //var svg3="<div id='rack_ps_"+getRackCode(row,j,i)+"' title='压合状态' class='monitor-icon my-monitor-icon '><svg t='1631691362068' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2502' width='20' height='20'><path d='M512 512m-448 0a448 448 0 1 0 896 0 448 448 0 1 0-896 0Z' p-id='2503' fill='red'></path></svg></div>";
                    // var svg3="<div id='rack_ps_"+getRackCode(row,j,i)+"' title='压合状态' class='monitor-icon my-monitor-icon '><svg t='1631708934643' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2547' width='18' height='18'><path d='M1024 127.937531v767.625183c0 70.665495-57.272035 127.937531-127.937531 127.93753h-767.625183c-70.665495 0-127.937531-57.272035-127.93753-127.93753v-767.625183c0-70.665495 57.272035-127.937531 127.93753-127.937531h767.625183c70.665495 0 127.937531 57.272035 127.937531 127.937531z' p-id='2548'></path></svg></div>"
                    //$(content).append(svg1).append(svg2).append(svg3);
                    //var ts1="<svg t='1631750916132' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2237'><path d='M93.37191 57.154573 930.62809 540.635608 93.37191 1024Z' p-id='2238' fill='red'></path></svg>";
                    var ts1="<div class='div-icon-bottom my-monitor-icon '  id='rack_ru_"+getRackCode(row,j,i)+"' title='运行状态'  ><svg t='1631751489798' class='icon icon-bottom' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='red'></path></svg></div>";
                    var ts2="<div class='div-icon-top my-monitor-icon '  id='rack_au_"+getRackCode(row,j,i)+"' title='自动状态'><svg t='1631752849637' class='icon icon-top' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2684'><path d='M1024 255.996 511.971 767.909 0 255.996 1024 255.996z' p-id='2685' fill='green'></path></svg></div>";
                    var ts3="<div class='div-icon-left my-monitor-icon ' id='rack_ps_"+getRackCode(row,j,i)+"' title='压合状态'><svg t='1631751489798' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='blue'></path></svg></div>";
                    var ts4="<div class='div-icon-right my-monitor-icon '><svg t='1631751489798' class='icon icon-right' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='green'></path></svg></div>";
                    $(content).append(ts1).append(ts2).append(ts3).append(ts4);
                    $(rowDiv).append(content);
                }
            }
        }
        $(".monitor-left").append(rowDiv);
    }
    var labDiv =$("<div class='div-icon-left-lab'><span style='font-weight: bold'>第7排-A22化成</span></div>");
    $(".monitor-left").append(labDiv);

   // $(".monitor-data").css({width:($(".monitor-row").width()-(2*col+24))/col});

    function auBgColor(val){
       if(val==0) return "#A09F9E";
       if(val==1) return "#0460FA";
    }
    function psBgColor(val){
        if(val==0) return "#A09F9E";
        if(val==1) return "#F57F03";
    }
    function ruBgColor(val){
        if(val==0) return "#F7FAF8"; //空闲，待机
        if(val==1) return "#033714"; //运行中
        if(val==2) return "#FA7304"; //维护
        if(val==3) return "#ff0000";//异常
        if(val==4) return "#F9CC05";//停机
    }



    function auDesc(val){
        if(val==0) return "手动";
        if(val==1) return "自动";
        if(val==null) return "非工作状态";
    }
    function psDesc(val){
        if(val==0) return "张开";
        if(val==1) return "闭合";
        if(val==null) return "非工作状态";
    }
    function ruDesc(val){
        if(val==0) return "空闲、待机"; //空闲，待机
        if(val==1) return "运行中"; //运行中
        if(val==2) return "维护中"; //维护
        if(val==3) return "报警中";//异常
        if(val==4) return "停机中";//停机
        if(val==null) return "非工作状态";
    }

    function offlineBgColor(){
        return "";
    }
    setInterval(function (){
        httputil.postDaemon({url:common.serverPath("/bus/monitor/charge/query/state"),
            data:JSON.stringify({data:rackCode})},function (d){
           if(d) {
              $(d).each(function(i,dd){
                  if(!dd.success)
                  {
                      $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                      $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                      $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                  }else{
                     if(dd.au ||dd.au==0 ){
                         $("path","#rack_au_"+dd.box).css({fill:auBgColor(dd.au)});
                     }else{
                         $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                     }
                     if(dd.ps||dd.ps==0){
                         $("path","#rack_ps_"+dd.box).css({fill:psBgColor(dd.ps)});
                     }else{
                         $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                     }
                     if(dd.ru||dd.ru==0){
                         $("#rack_"+dd.box).css({backgroundColor:''});
                         $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                         if(dd.ru==3){
                             $("#rack_"+dd.box).css({backgroundColor:ruBgColor(dd.ru)});
                             $("path","#rack_au_"+dd.box).css({fill:ruBgColor(dd.ru)});
                             $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                             $("path","#rack_ps_"+dd.box).css({fill:ruBgColor(dd.ru)});
                         }

                     }else{
                         $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                     }
                  }
                  $("#rack_"+dd.box).data("rack_box_state",dd);
              });
           }
        },function(err){

        });
    },2000);

    //==================================================================================================================================
    //上中间
    var row1 = 11;
    var rackCode1 = [];
    $(".monitor-center").empty();
    for(var i = 0;i<=mylayer;i++){
        var rowDiv ;
        if(i==0)
            rowDiv = $("<div class='monitor-row-header monitor-row-"+i+"'></div>");
        else
            rowDiv=$("<div class='monitor-row monitor-row-"+i+"'></div>");
        for(var j = 0;j<=col;j++){
            if(i==0){
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-header monitor-top-left-scale'><span>"+j+"</span></div>")
                else
                    $(rowDiv).append("<div class='monitor-data monitor-row-col-header monitor-top-right-scale'><span>"+j+"</span></div>")
            }
            else{
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-main  monitor-col-scale'><span>"+i+"</span></div>")
                else{
                    rackCode.push(getRackCode(row1,j,i));
                    var content=$("<div  class='blockDts monitor-data monitor-row-col-main  monitor-row-col monitor-row-"+i+"-"+j+"' id='rack_"+getRackCode(row1,j,i)+"' data-rackCode='"+getRackCode(row1,j,i)+"'></div>");
                    var ts1="<div class='div-icon-bottom my-monitor-icon '  id='rack_ru_"+getRackCode(row1,j,i)+"' title='运行状态'  ><svg t='1631751489798' class='icon icon-bottom' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='red'></path></svg></div>";
                    var ts2="<div class='div-icon-top my-monitor-icon '  id='rack_au_"+getRackCode(row1,j,i)+"' title='自动状态'><svg t='1631752849637' class='icon icon-top' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2684'><path d='M1024 255.996 511.971 767.909 0 255.996 1024 255.996z' p-id='2685' fill='green'></path></svg></div>";
                    var ts3="<div class='div-icon-left my-monitor-icon ' id='rack_ps_"+getRackCode(row1,j,i)+"' title='压合状态'><svg t='1631751489798' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='blue'></path></svg></div>";
                    var ts4="<div class='div-icon-right my-monitor-icon '><svg t='1631751489798' class='icon icon-right' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='green'></path></svg></div>";

                    $(content).append(ts1).append(ts2).append(ts3).append(ts4);
                    $(rowDiv).append(content);
                }
            }
        }
        $(".monitor-center").append(rowDiv);
    }
    var labDiv11 =$("<div class='div-icon-left-lab'><span style='font-weight: bold'>第11排-A22分容</span></div>");
    $(".monitor-center").append(labDiv11);

    // $(".monitor-data").css({width:($(".monitor-row").width()-(2*col+24))/col});
    setInterval(function (){
        httputil.postDaemon({url:common.serverPath("/bus/monitor/charge/query/state"),
            data:JSON.stringify({data:rackCode1})},function (d){
            if(d) {

                $(d).each(function(i,dd){
                    if(!dd.success)
                    {
                        $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                    }else{
                        if(dd.au  ||dd.au==0){
                            $("path","#rack_au_"+dd.box).css({fill:auBgColor(dd.au)});
                        }else{
                            $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ps ||dd.ps==0){
                            $("path","#rack_ps_"+dd.box).css({fill:psBgColor(dd.ps)});
                        }else{
                            $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ru ||dd.ru==0){
                            $("#rack_"+dd.box).css({backgroundColor:''});
                            $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            if(dd.ru==3){
                                $("#rack_"+dd.box).css({backgroundColor:ruBgColor(dd.ru)});
                                $("path","#rack_au_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ps_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            }

                        }else{
                            $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        }
                    }
                    $("#rack_"+dd.box).data("rack_box_state",dd);
                });
            }
        },function(err){

        });
    },2000);



    //==================================================================================================================================
    //上右
    var row2 = 12;
    var rackCode2 = [];
    $(".monitor-right").empty();
    for(var i = 0;i<=mylayer;i++){
        var rowDiv ;
        if(i==0)
            rowDiv = $("<div class='monitor-row-header monitor-row-"+i+"'></div>");
        else
            rowDiv=$("<div class='monitor-row monitor-row-"+i+"'></div>");
        for(var j = 0;j<=col;j++){
            if(i==0){
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-header monitor-top-left-scale'><span>"+j+"</span></div>")
                else
                    $(rowDiv).append("<div class='monitor-data monitor-row-col-header monitor-top-right-scale'><span>"+j+"</span></div>")
            }
            else{
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-main  monitor-col-scale'><span>"+i+"</span></div>")
                else{
                    rackCode.push(getRackCode(row2,j,i));
                    var content=$("<div  class='blockDts monitor-data monitor-row-col-main  monitor-row-col monitor-row-"+i+"-"+j+"' id='rack_"+getRackCode(row2,j,i)+"'></div>");
                    var ts1="<div class='div-icon-bottom my-monitor-icon '  id='rack_ru_"+getRackCode(row2,j,i)+"' title='运行状态'  ><svg t='1631751489798' class='icon icon-bottom' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='red'></path></svg></div>";
                    var ts2="<div class='div-icon-top my-monitor-icon '  id='rack_au_"+getRackCode(row2,j,i)+"' title='自动状态'><svg t='1631752849637' class='icon icon-top' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2684'><path d='M1024 255.996 511.971 767.909 0 255.996 1024 255.996z' p-id='2685' fill='green'></path></svg></div>";
                    var ts3="<div class='div-icon-left my-monitor-icon ' id='rack_ps_"+getRackCode(row2,j,i)+"' title='压合状态'><svg t='1631751489798' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='blue'></path></svg></div>";
                    var ts4="<div class='div-icon-right my-monitor-icon '><svg t='1631751489798' class='icon icon-right' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='green'></path></svg></div>";

                    $(content).append(ts1).append(ts2).append(ts3).append(ts4);
                    $(rowDiv).append(content);
                }
            }
        }
        $(".monitor-right").append(rowDiv);
    }
    var labDiv12 =$("<div class='div-icon-left-lab'><span style='font-weight: bold'>第12排-A22分容</span></div>");
    $(".monitor-right").append(labDiv12);
    // $(".monitor-data").css({width:($(".monitor-row").width()-(2*col+24))/col});

    setInterval(function (){
        httputil.postDaemon({url:common.serverPath("/bus/monitor/charge/query/state"),
            data:JSON.stringify({data:rackCode2})},function (d){
            if(d) {

                $(d).each(function(i,dd){
                    if(!dd.success)
                    {
                        $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                    }else{
                        if(dd.au ||dd.au==0){
                            $("path","#rack_au_"+dd.box).css({fill:auBgColor(dd.au)});
                        }else{
                            $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ps ||dd.ps==0){
                            $("path","#rack_ps_"+dd.box).css({fill:psBgColor(dd.ps)});
                        }else{
                            $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ru ||dd.ru==0){
                            $("#rack_"+dd.box).css({backgroundColor:''});
                            $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            if(dd.ru==3){
                                $("#rack_"+dd.box).css({backgroundColor:ruBgColor(dd.ru)});
                                $("path","#rack_au_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ps_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            }

                        }else{
                            $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        }
                    }
                    $("#rack_"+dd.box).data("rack_box_state",dd);
                });
            }
        },function(err){

        });
    },2000);


    /***
     * 下部分
     * @param val
     * @returns {string|*}
     */
   //=================================================================================================================================
    var row4 = 8;
    var rackCode4 = [];
    $(".monitor-left-btm").empty();
    for(var i = 0;i<=mylayer;i++){
        var rowDiv ;
        if(i==0)
            rowDiv = $("<div class='monitor-row-header monitor-row-"+i+"'></div>");
        else
            rowDiv=$("<div class='monitor-row monitor-row-"+i+"'></div>");
        for(var j = 0;j<=col;j++){
            if(i==0){
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-header monitor-top-left-scale'><span>"+j+"</span></div>")
                else
                    $(rowDiv).append("<div class='monitor-data monitor-row-col-header monitor-top-right-scale'><span>"+j+"</span></div>")
            }
            else{
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-main  monitor-col-scale'><span>"+i+"</span></div>")
                else{
                    rackCode.push(getRackCode(row4,j,i));
                    var content=$("<div  class='blockDts monitor-data monitor-row-col-main  monitor-row-col monitor-row-"+i+"-"+j+"' id='rack_"+getRackCode(row4,j,i)+"'></div>");
                    // var svg1="<div id='rack_ru_"+getRackCode(row,j,i)+"' title='运行状态' class='monitor-icon my-monitor-icon '><svg t='1631691362068' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2502' width='20' height='20'><path d='M512 512m-448 0a448 448 0 1 0 896 0 448 448 0 1 0-896 0Z' p-id='2503' fill='red'></path></svg></div>";
                    // var svg2="<div  id='rack_au_"+getRackCode(row,j,i)+"' title='自动状态' class='monitor-icon my-monitor-icon '><svg t='1631708741812' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2237' width='20' height='20'><path d='M512 6.4C505.6 0 492.8 0 480 0s-25.6 0-32 6.4c-12.8 6.4-19.2 19.2-25.6 25.6L6.4 761.6c-12.8 19.2-12.8 44.8 0 64 6.4 12.8 12.8 12.8 25.6 19.2s19.2 6.4 32 6.4h819.2c12.8 0 25.6 0 32-6.4 12.8-6.4 19.2-12.8 25.6-19.2 12.8-19.2 12.8-44.8 0-64L537.6 32C531.2 25.6 524.8 12.8 512 6.4z' fill='red' p-id='2238'></path></svg></div>"
                    // //var svg2="<div id='rack_au_"+getRackCode(row,j,i)+"' title='自动状态' class='monitor-icon my-monitor-icon '><svg t='1631691362068' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2502' width='20' height='20'><path d='M512 512m-448 0a448 448 0 1 0 896 0 448 448 0 1 0-896 0Z' p-id='2503' fill='red'></path></svg></div>";
                    // //var svg3="<div id='rack_ps_"+getRackCode(row,j,i)+"' title='压合状态' class='monitor-icon my-monitor-icon '><svg t='1631691362068' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2502' width='20' height='20'><path d='M512 512m-448 0a448 448 0 1 0 896 0 448 448 0 1 0-896 0Z' p-id='2503' fill='red'></path></svg></div>";
                    // var svg3="<div id='rack_ps_"+getRackCode(row,j,i)+"' title='压合状态' class='monitor-icon my-monitor-icon '><svg t='1631708934643' class='icon' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2547' width='18' height='18'><path d='M1024 127.937531v767.625183c0 70.665495-57.272035 127.937531-127.937531 127.93753h-767.625183c-70.665495 0-127.937531-57.272035-127.93753-127.93753v-767.625183c0-70.665495 57.272035-127.937531 127.93753-127.937531h767.625183c70.665495 0 127.937531 57.272035 127.937531 127.937531z' p-id='2548'></path></svg></div>"
                    //$(content).append(svg1).append(svg2).append(svg3);

                    //var ts1="<svg t='1631750916132' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2237'><path d='M93.37191 57.154573 930.62809 540.635608 93.37191 1024Z' p-id='2238' fill='red'></path></svg>";
                    var ts1="<div class='div-icon-bottom my-monitor-icon '  id='rack_ru_"+getRackCode(row4,j,i)+"' title='运行状态'  ><svg t='1631751489798' class='icon icon-bottom' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='red'></path></svg></div>";
                    var ts2="<div class='div-icon-top my-monitor-icon '  id='rack_au_"+getRackCode(row4,j,i)+"' title='自动状态'><svg t='1631752849637' class='icon icon-top' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2684'><path d='M1024 255.996 511.971 767.909 0 255.996 1024 255.996z' p-id='2685' fill='green'></path></svg></div>";
                    var ts3="<div class='div-icon-left my-monitor-icon ' id='rack_ps_"+getRackCode(row4,j,i)+"' title='压合状态'><svg t='1631751489798' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='blue'></path></svg></div>";
                    var ts4="<div class='div-icon-right my-monitor-icon '><svg t='1631751489798' class='icon icon-right' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='green'></path></svg></div>";

                    $(content).append(ts1).append(ts2).append(ts3).append(ts4);
                    $(rowDiv).append(content);
                }
            }
        }
        $(".monitor-left-btm").append(rowDiv);
    }
    var labDiv07 =$("<div class='div-icon-left-lab'><span style='font-weight: bold'>第8排-A21化成</span></div>");
    $(".monitor-left-btm").append(labDiv07);

    // $(".monitor-data").css({width:($(".monitor-row").width()-(2*col+24))/col});

    setInterval(function (){
        httputil.postDaemon({url:common.serverPath("/bus/monitor/charge/query/state"),
            data:JSON.stringify({data:rackCode4})},function (d){
            if(d) {

                $(d).each(function(i,dd){
                    if(!dd.success)
                    {
                        $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                    }else{
                        if(dd.au ||dd.au==0){
                            $("path","#rack_au_"+dd.box).css({fill:auBgColor(dd.au)});
                        }else{
                            $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ps ||dd.ps==0){
                            $("path","#rack_ps_"+dd.box).css({fill:psBgColor(dd.ps)});
                        }else{
                            $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ru ||dd.ru==0){
                            $("#rack_"+dd.box).css({backgroundColor:''});
                            $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            if(dd.ru==3){
                                $("#rack_"+dd.box).css({backgroundColor:ruBgColor(dd.ru)});
                                $("path","#rack_au_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ps_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            }

                        }else{
                            $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        }
                    }
                    $("#rack_"+dd.box).data("rack_box_state",dd);
                });
            }
        },function(err){

        });
    },2000);

    //==================================================================================================================================
    //下中间
    var row5 =9;
    var rackCode5 = [];
    $(".monitor-center-btm").empty();
    for(var i = 0;i<=mylayer;i++){
        var rowDiv ;
        if(i==0)
            rowDiv = $("<div class='monitor-row-header monitor-row-"+i+"'></div>");
        else
            rowDiv=$("<div class='monitor-row monitor-row-"+i+"'></div>");
        for(var j = 0;j<=col;j++){
            if(i==0){
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-header monitor-top-left-scale'><span>"+j+"</span></div>")
                else
                    $(rowDiv).append("<div class='monitor-data monitor-row-col-header monitor-top-right-scale'><span>"+j+"</span></div>")
            }
            else{
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-main  monitor-col-scale'><span>"+i+"</span></div>")
                else{
                    rackCode.push(getRackCode(row5,j,i));
                    var content=$("<div  class='blockDts monitor-data monitor-row-col-main  monitor-row-col monitor-row-"+i+"-"+j+"' id='rack_"+getRackCode(row5,j,i)+"'></div>");
                    var ts1="<div class='div-icon-bottom my-monitor-icon '  id='rack_ru_"+getRackCode(row5,j,i)+"' title='运行状态'  ><svg t='1631751489798' class='icon icon-bottom' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='red'></path></svg></div>";
                    var ts2="<div class='div-icon-top my-monitor-icon '  id='rack_au_"+getRackCode(row5,j,i)+"' title='自动状态'><svg t='1631752849637' class='icon icon-top' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2684'><path d='M1024 255.996 511.971 767.909 0 255.996 1024 255.996z' p-id='2685' fill='green'></path></svg></div>";
                    var ts3="<div class='div-icon-left my-monitor-icon ' id='rack_ps_"+getRackCode(row5,j,i)+"' title='压合状态'><svg t='1631751489798' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='blue'></path></svg></div>";
                    var ts4="<div class='div-icon-right my-monitor-icon '><svg t='1631751489798' class='icon icon-right' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='green'></path></svg></div>";

                    $(content).append(ts1).append(ts2).append(ts3).append(ts4);
                    $(rowDiv).append(content);
                }
            }
        }
        $(".monitor-center-btm").append(rowDiv);
    }
    var labDiv09 =$("<div class='div-icon-left-lab'><span style='font-weight: bold'>第9排-A21分容</span></div>");
    $(".monitor-center-btm").append(labDiv09);

    // $(".monitor-data").css({width:($(".monitor-row").width()-(2*col+24))/col});
    setInterval(function (){
        httputil.postDaemon({url:common.serverPath("/bus/monitor/charge/query/state"),
            data:JSON.stringify({data:rackCode5})},function (d){
            if(d) {

                $(d).each(function(i,dd){
                    if(!dd.success)
                    {
                        $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                    }else{
                        if(dd.au ||dd.au==0){
                            $("path","#rack_au_"+dd.box).css({fill:auBgColor(dd.au)});
                        }else{
                            $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ps ||dd.ps==0){
                            $("path","#rack_ps_"+dd.box).css({fill:psBgColor(dd.ps)});
                        }else{
                            $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ru ||dd.ru==0){
                            $("#rack_"+dd.box).css({backgroundColor:''});
                            $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            if(dd.ru==3){
                                $("#rack_"+dd.box).css({backgroundColor:ruBgColor(dd.ru)});
                                $("path","#rack_au_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ps_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            }

                        }else{
                            $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        }
                    }
                    $("#rack_"+dd.box).data("rack_box_state",dd);
                });
            }
        },function(err){

        });
    },2000);



    //==================================================================================================================================
    //下右
    var row6 = 10;
    var rackCode6 = [];
    $(".monitor-right-btm").empty();
    for(var i = 0;i<=mylayer;i++){
        var rowDiv ;
        if(i==0)
            rowDiv = $("<div class='monitor-row-header monitor-row-"+i+"'></div>");
        else
            rowDiv=$("<div class='monitor-row monitor-row-"+i+"'></div>");
        for(var j = 0;j<=col;j++){
            if(i==0){
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-header monitor-top-left-scale'><span>"+j+"</span></div>")
                else
                    $(rowDiv).append("<div class='monitor-data monitor-row-col-header monitor-top-right-scale'><span>"+j+"</span></div>")
            }
            else{
                if(j==0)
                    $(rowDiv).append("<div class='monitor-data-1 monitor-row-col-main  monitor-col-scale'><span>"+i+"</span></div>")
                else{
                    rackCode.push(getRackCode(row6,j,i));
                    var content=$("<div class='blockDts monitor-data monitor-row-col-main  monitor-row-col monitor-row-"+i+"-"+j+"' id='rack_"+getRackCode(row6,j,i)+"'></div>");
                    var ts1="<div class='div-icon-bottom my-monitor-icon '  id='rack_ru_"+getRackCode(row6,j,i)+"' title='运行状态'  ><svg t='1631751489798' class='icon icon-bottom' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='red'></path></svg></div>";
                    var ts2="<div class='div-icon-top my-monitor-icon '  id='rack_au_"+getRackCode(row6,j,i)+"' title='自动状态'><svg t='1631752849637' class='icon icon-top' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2684'><path d='M1024 255.996 511.971 767.909 0 255.996 1024 255.996z' p-id='2685' fill='green'></path></svg></div>";
                    var ts3="<div class='div-icon-left my-monitor-icon ' id='rack_ps_"+getRackCode(row6,j,i)+"' title='压合状态'><svg t='1631751489798' class='icon icon-left' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='blue'></path></svg></div>";
                    var ts4="<div class='div-icon-right my-monitor-icon '><svg t='1631751489798' class='icon icon-right' viewBox='0 0 1024 1024' version='1.1' xmlns='http://www.w3.org/2000/svg' p-id='2370' ><path d='M0 767.909l512.029-511.913L1024 767.909 0 767.909z' p-id='2371' fill='green'></path></svg></div>";

                    $(content).append(ts1).append(ts2).append(ts3).append(ts4);
                    $(rowDiv).append(content);
                }
            }
        }
        $(".monitor-right-btm").append(rowDiv);
    }
    var labDiv10 =$("<div class='div-icon-left-lab'><span style='font-weight: bold'>第10排-A21分容</span></div>");
    $(".monitor-right-btm").append(labDiv10);

    // $(".monitor-data").css({width:($(".monitor-row").width()-(2*col+24))/col});
    setInterval(function (){
        httputil.postDaemon({url:common.serverPath("/bus/monitor/charge/query/state"),
            data:JSON.stringify({data:rackCode6})},function (d){
            if(d) {

                $(d).each(function(i,dd){
                    if(!dd.success)
                    {
                        $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                    }else{
                        if(dd.au ||dd.au==0){
                            $("path","#rack_au_"+dd.box).css({fill:auBgColor(dd.au)});
                        }else{
                            $("path","#rack_au_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ps ||dd.ps==0){
                            $("path","#rack_ps_"+dd.box).css({fill:psBgColor(dd.ps)});
                        }else{
                            $("path","#rack_ps_"+dd.box).css({fill: offlineBgColor()});
                        }
                        if(dd.ru ||dd.ru==0){
                            $("#rack_"+dd.box).css({backgroundColor:''});
                            $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            if(dd.ru==3){
                                $("#rack_"+dd.box).css({backgroundColor:ruBgColor(dd.ru)});
                                $("path","#rack_au_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ru_"+dd.box).css({fill:ruBgColor(dd.ru)});
                                $("path","#rack_ps_"+dd.box).css({fill:ruBgColor(dd.ru)});
                            }

                        }else{
                            $("path","#rack_ru_"+dd.box).css({fill: offlineBgColor()});
                        }
                    }
                    $("#rack_"+dd.box).data("rack_box_state",dd);
                });
            }
        },function(err){

        });
    },2000);



    //格式化时间
    function filterTime(val){
        if(val < 10){
            return "0" + val;
        }else{
            return val;
        }
    }
    //定时发布
    var time = new Date();
    var submitTime = time.getFullYear()+'-'+filterTime(time.getMonth()+1)+'-'+filterTime(time.getDate())+' '+filterTime(time.getHours())+':'+filterTime(time.getMinutes())+':'+filterTime(time.getSeconds());



    $('.blockDts').click(function(){
        cellDts($(this)[0].id)
    })

    var subtips;
    $(".blockDts").hover(function () {
        var dd =  $(this).data("rack_box_state");
        if(typeof dd ==="undefined")
            return ;
        $("#state-right-box",".rack_box_dts_slider").text(dd.box);
        $("#state-right-au",".rack_box_dts_slider").text(auDesc(dd.au));
        $("#state-right-ps",".rack_box_dts_slider").text(psDesc(dd.ps));
        $("#state-right-ru",".rack_box_dts_slider").text(ruDesc(dd.ru));
        $("#state-right-mg",".rack_box_dts_slider").text(dd.mg);
        var divLeft = $(this).offset().left+30;
        var divTop = $(this).offset().top+30;
        var documentBodyW = $(document.body).width();
        var documentBodyH =$(document.body).height();
         var myleft = divLeft;
         var mytop =divTop;
        if(divLeft+250>documentBodyW){
            myleft = divLeft-300;
        }
        if(divTop+200>documentBodyH){
            mytop=divTop-250;
        }
        $(".rack_box_dts_slider").css({top:mytop,left:myleft});
        $(".rack_box_dts_slider").show();
    }, function () {
        $(".rack_box_dts_slider").hide();
    });
    function openMsg(obj,dd) {
        var id = $(obj).attr("id");
        subtips = layer.tips(ss, '#'+id, { tips: [2, '#ff6700'], area: 'auto',  time: 30000 });
    }
})