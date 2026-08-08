var $, tab, dataStr, layer;
// layui.config({
//   base: "js/"
// }).extend({
//   "bodyTab": "bodyTab"
// })
layui.use(['bodyTab', 'form', 'element', 'layer', 'jquery', 'checkLogin','httputil','common'], function () {
  var form = layui.form,
    checkLogin = layui.checkLogin;
  element = layui.element;
  $ = layui.$;
  var httputil = layui.httputil;
  var common = layui.common;
  layer = parent.layer === undefined ? layui.layer : top.layer;
  tab = layui.bodyTab({
    openTabNum: "50",  //最大可打开窗口数量
    url: "json/navs.json" //获取菜单json地址
  });
  //检查是否登录
  checkLogin.check();
  var defaultMenuGroup = "FMS";
  //获取具有的菜单组
  var menuGroup = [];
  var mGroup = ["FMS","PM","WMS","BI","MES","PLM","OMS","LMS","WCS","PCS"]
  httputil.post({url: common.authPath("/menu/get-menu-group")},function(data){
    //menuGroup=data;
    //mGroup = $.extend({}, data, mGroup);
    //var ss = Object.assign(data,mGroup);
    $(data).each(function(i,d){
      if(mGroup.indexOf(d)==-1){
        mGroup.push(d);
      }
    });
    menuGroup.length = 0;
    $(mGroup).each(function(i,dd){
      if(data.indexOf(dd)>=0){
        menuGroup.push(dd)
      }
    });
    $(".nav-menu-group").empty();
    $(".menu-top").empty();
    $(".menuGroupBtn").unbind("click");
    $(menuGroup).each(function(i,d){
         // var mBtn = $("<a href='javascript:;' class='seraph menuGroupStyle menuGroupBtn'>"+d+"</a>");
         // $(mBtn).data("menuGroupKey",d);
         // $(".nav-menu-group").append(mBtn);
      //顶部菜单
      var menuTop =$("<li class='layui-nav-item' id='"+d+"' data-menu='contentManagement'>");
      var menuLi = $("<a href='javascript:;' class='menuGroupBtn'><i class='seraph icon-caidan'></i><cite>"+common.sysCode()[d]+"</cite></a>");
      $(menuTop).append(menuLi);
      $(".menu-top").append(menuTop);
      $(menuLi).data("menuGroupKey",d);
      $(".menuGroupBtn").bind("click",function(e){
        defaultMenuGroup = $(this).data("menuGroupKey");
        getData($(this).data("menu"));
        //渲染顶部窗口
        tab.tabMove();
      });

    });
    $("#"+defaultMenuGroup).addClass("layui-this");
  },function(data){

  });

  //通过顶部菜单获取左侧二三级菜单   注：此处只做演示之用，实际开发中通过接口传参的方式获取导航数据
  function getData(json) {
      httputil.post({url: common.authPath("/menu/dir"),data:JSON.stringify({data:defaultMenuGroup})},function(data){
      dataStr = data;
      tab.render();
    },function(data){

    });
    /*
    $.getJSON(tab.tabConfig.url, function (data) {
      if (json == "contentManagement") {
        dataStr = data.contentManagement;
        //重新渲染左侧菜单
        tab.render();
      } else if (json == "memberCenter") {
        dataStr = data.memberCenter;
        //重新渲染左侧菜单
        tab.render();
      } else if (json == "systemeSttings") {
        dataStr = data.systemeSttings;
        //重新渲染左侧菜单
        tab.render();
      } else if (json == "seraphApi") {
        dataStr = data.seraphApi;
        //重新渲染左侧菜单
        tab.render();
      }
    })
     */
    //初始化用户
    var currentUser =layui.data("currentUser").currentUserInfo || "匿名用户";
    $(".userName").text(currentUser.realName);
  }
  //页面加载时判断左侧菜单是否显示
  //通过顶部菜单获取左侧菜单
  $(".topLevelMenus li,.mobileTopLevelMenus dd").click(function () {
    if ($(this).parents(".mobileTopLevelMenus").length != "0") {
      $(".topLevelMenus li").eq($(this).index()).addClass("layui-this").siblings().removeClass("layui-this");
    } else {
      $(".mobileTopLevelMenus dd").eq($(this).index()).addClass("layui-this").siblings().removeClass("layui-this");
    }
    $(".layui-layout-admin").removeClass("showMenu");
    $("body").addClass("site-mobile");
    getData($(this).data("menu"));
    //渲染顶部窗口
    tab.tabMove();
  })


  //隐藏左侧导航
  $(".hideMenu").click(function () {
    if ($(".topLevelMenus li.layui-this a").data("url")) {
      layer.msg("此栏目状态下左侧菜单不可展开");  //主要为了避免左侧显示的内容与顶部菜单不匹配
      return false;
    }
    $(".layui-layout-admin").toggleClass("showMenu");
    //渲染顶部窗口
    tab.tabMove();
  })

  //通过顶部菜单获取左侧二三级菜单   注：此处只做演示之用，实际开发中通过接口传参的方式获取导航数据
  getData("contentManagement");
  //初始化
  //layui-nav-item layui-this
  //手机设备的简单适配
  $('.site-tree-mobile').on('click', function () {
    $('body').addClass('site-mobile');
  });
  $('.site-mobile-shade').on('click', function () {
    $('body').removeClass('site-mobile');
  });

  // 添加新窗口
  $("body").on("click", ".layui-nav .layui-nav-item a:not('.mobileTopLevelMenus .layui-nav-item a')", function () {
    //如果不存在子级
    if ($(this).siblings().length == 0) {
      addTab($(this));
      $('body').removeClass('site-mobile');  //移动端点击菜单关闭菜单层
    }
    $(this).parent("li").siblings().removeClass("layui-nav-itemed");
  })

  //清除缓存
  $(".clearCache").click(function () {
    window.sessionStorage.clear();
    window.localStorage.clear();
    var index = layer.msg('清除缓存中，请稍候', { icon: 16, time: false, shade: 0.8 });
    // setTimeout(function () {
    //
    // }, 1000);
    layer.close(index);
    layer.msg("缓存清除成功！");
    location.reload();
  })

  //刷新后还原打开的窗口
  if (cacheStr == "true") {
    if (window.sessionStorage.getItem("menu") != null) {
      menu = JSON.parse(window.sessionStorage.getItem("menu"));
      curmenu = window.sessionStorage.getItem("curmenu");
      var openTitle = '';
      for (var i = 0; i < menu.length; i++) {
        openTitle = '';
        menu[i].icon = '&#xe630;';
        if (menu[i].icon) {
          if (menu[i].icon.split("-")[0] == 'icon') {
            openTitle += '<i class="seraph ' + menu[i].icon + '"></i>';
          } else {
            openTitle += '<i class="layui-icon">' + menu[i].icon + '</i>';
          }
        }
        openTitle += '<cite>' + menu[i].title + '</cite>';
        openTitle += '<i class="layui-icon layui-unselect layui-tab-close" data-id="' + menu[i].layId + '">&#x1006;</i>';
        element.tabAdd("bodyTab", {
          title: openTitle,
          content: "<iframe src='" + menu[i].href + "' data-id='" + menu[i].layId + "'></frame>",
          id: menu[i].layId
        })
        //定位到刷新前的窗口
        if (curmenu != "undefined") {
          if (curmenu == '' || curmenu == "null") {  //定位到后台首页
            element.tabChange("bodyTab", '');
          } else if (JSON.parse(curmenu).title == menu[i].title) {  //定位到刷新前的页面
            element.tabChange("bodyTab", menu[i].layId);
          }
        } else {
          element.tabChange("bodyTab", menu[menu.length - 1].layId);
        }
      }
      //渲染顶部窗口
      tab.tabMove();
    }
  } else {
    window.sessionStorage.removeItem("menu");
    window.sessionStorage.removeItem("curmenu");
  }
})

//打开新窗口
function addTab(_this) {
  tab.tabAdd(_this);
}

//图片管理弹窗
function showImg() {
  $.getJSON('json/images.json', function (json) {
    var res = json;
    layer.photos({
      photos: res,
      anim: 5
    });
  });
}
