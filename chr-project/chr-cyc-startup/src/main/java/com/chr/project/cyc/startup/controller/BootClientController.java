package com.chr.project.cyc.startup.controller;

import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.idgen.IdGenerator;
import com.chr.project.cyc.startup.client.CustomNettyClient;
import com.chr.project.cyc.startup.client.ShareData;
import com.chr.tcp.client.DefaultTcpConnection;
import com.chr.tcp.client.TcpConnection;
import com.chr.tcp.protocol.BizBuffer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * @Class BootClientController
 * @author: wanghao
 * @Date:2021/12/29 14:35
 * @Version 1.0
 */
@RestController
@RequestMapping("netty")
public class BootClientController {
    @Autowired
    private IdGenerator idGenerator;
    private  TcpConnection connection;
    @GetMapping("boot")
    public String boot() throws InterruptedException, IOException {
        if(null !=connection)
           connection.close();
        connection = DefaultTcpConnection.connect("10.2.104.24", 8080);
        return "ok";
    }

    @GetMapping("close")
    public String close() {
        connection.close();
        return "ok";
    }

    @PostMapping("env")
    public ResponseEntity env(@RequestBody Request<String> data) throws InterruptedException, IOException {
      if(!Request.isRequest(data))
          return ResponseEntity.error();
       BizBuffer bizBuffer =connection.send(data.getData().getBytes("UTF-8"), "POST".getBytes("UTF-8"));
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String path = "D:\\temp\\client\\";
        String dst = path+Thread.currentThread().getName()+ UUID.randomUUID().toString()+dateFormat.format(new Date())+".txt";
        FileOutputStream s = new FileOutputStream(dst,true);
        s.write(bizBuffer.getSrc());
        s.write(("\n").getBytes());
        s.close();
        return ResponseEntity.success(new String(bizBuffer.getSrc(),"UTF-8"));
    }
    @GetMapping("getid")
    public long getId() throws InterruptedException {
       String URL="jdbc:mysql://10.2.104.77:3306/c-mes-cyc-fms?useUnicode=true&characterEncoding=UTF-8&allowMultiQueries=true&rewriteBatchedStatements=true&useSSL=false";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(URL,"mes","123456");
            String sql = "insert into TrayOrToolInfo(Id,CreateTime,TrayNo,UseState,CellNumber,Length,Width,TrayType,CreateUser)" +
                    "values (?,?,?,?,?,?,?,?,?)";
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            int [] arr = {179,834,10,11,12,13,14,15,16,17,18,18};
            //A21TPM  0001  1*24
            //A22TP    00001 2*18
            for(int i =1 ; i<99900;i++){
//                if(Arrays.asList(arr).contains(i))
//                    continue;
                Long uuid = idGenerator.getId();// UUID.randomUUID().toString().replace("-","");
                preparedStatement.setLong(1,uuid);
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                preparedStatement.setString(2,simpleDateFormat.format(new Date()));
                String trayPrefix = "A21TP";
                String suffix = String.format("%05d", i);
                preparedStatement.setString(3,trayPrefix+suffix);
                preparedStatement.setInt(4,0);
                preparedStatement.setInt(5,24);
                preparedStatement.setInt(6,12);
                preparedStatement.setInt(7,2);
                preparedStatement.setInt(8,501);
                preparedStatement.setString(9,"wanghao");
                int j = preparedStatement.executeUpdate();
            }

        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        return idGenerator.getId();
    }
}
