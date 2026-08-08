package com.chr.idgen;

import com.chr.common.exception.BussinessException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Class SnowFlakeWoker
 * @author: wanghao
 * @Date:2022/1/5 7:55
 * @Version 1.0
 */
public class SnowFlakeWorker {


    private volatile static SnowFlakeWorker snowFlakeWorkerInstance;

    // 1位标识部分    -      41位时间戳部分        -         10位节点部分     12位序列号部分
    /** 0 - 0000000000 0000000000 0000000000 0000000000 0 - 00000 - 00000 - 000000000000 */
    /**
     * 起始的时间戳
     */
    private final static long START_STMP = 1288834974657L;

    /**
     * 每一部分占用的位数
     */
    private final static long SEQUENCE_BIT = 12;  // 序列号占用的位数
    private final static long WORK_BIT = 10;    // 机器标识占用的位数

    /**
     * WORK_NUM最大值 1023
     */
    private final static long MAX_WORK_NUM = -1L ^ (-1L << WORK_BIT);
    /**
     * SEQUENCE最大值 4095
     */
    private final static long MAX_SEQUENCE = -1L ^ (-1L << SEQUENCE_BIT);

    private final static long WORKER_ID_BITS = 10L;
    private final static long MAX_WORKER_ID = -1L ^ (-1L << WORKER_ID_BITS);
    private final static long SEQUENCE_BITS = 12L;

    private final static long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private final static long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private final static long SEQUENCE_MASK = -1L ^ (-1L << SEQUENCE_BITS);

    private static long LAST_TIMESTAMP = -1L;
    /**
     * 每一部分向左的位移
     */
    private final static long WORK_LEFT = SEQUENCE_BIT;
    private final static long TIMESTMP_LEFT = WORK_LEFT + WORK_BIT;

    private long workId;
    private long sequence = 0L;  //序列号
    private long lastStmp = -1L; //上一次时间戳
    //最大的容忍时间
    private long MAX_BACKWARD_MS = 3L;

    /** 步长, 1024 */
    private static long stepSize = 2 << 9;
    /** 基础序列号, 每发生一次时钟回拨即改变, basicSequence += stepSize */
    private long basicSequence = 0L;

    private SnowFlakeWorker(long workId) {

        if (workId > MAX_WORK_NUM || workId < 0) {
            throw new IllegalArgumentException("datacenterId can't be greater than MAX_DATACENTER_NUM or less than 0");
        }
        this.workId = workId;
    }

    protected synchronized static SnowFlakeWorker init(long workId) {
        snowFlakeWorkerInstance = new SnowFlakeWorker(workId);
        return snowFlakeWorkerInstance;
    }

    public static SnowFlakeWorker getInstance() {
        return snowFlakeWorkerInstance;
    }

    /**
     * 产生下一个ID
     */
    public synchronized long nextId() {
        long currStmp = getNewstmp();
        if (currStmp < lastStmp) {
            return handleClockBackwards(currStmp);
        }

        if (currStmp == lastStmp) {
            // 相同毫秒内，序列号自增
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 同一毫秒的序列数已经达到最大
            if (sequence == 0L) {
                currStmp = getNextMill();
            }
        } else {
            // 不同毫秒内，序列号置为 basicSequence
            sequence = basicSequence;
        }

        lastStmp = currStmp;

        return (currStmp - START_STMP) << TIMESTMP_LEFT  // 时间戳部分
                | workId << WORK_LEFT                    // 节点部分
                | sequence;                              // 序列号部分
    }

    /**
     * 处理时钟回拨
     */
    private long handleClockBackwards(long currStmp) {
        basicSequence += stepSize;
        if (basicSequence == MAX_SEQUENCE + 1) {
            basicSequence = 0;
            currStmp = getNextMill();
        }
        sequence = basicSequence;

        lastStmp = currStmp;

        return (currStmp - START_STMP) << TIMESTMP_LEFT  // 时间戳部分
                | workId << WORK_LEFT                    // 节点部分
                | sequence;                              // 序列号部分
    }

    private long getNextMill() {
        long mill = getNewstmp();
        while (mill <= lastStmp) {
            mill = getNewstmp();
        }
        return mill;
    }

    private long getNewstmp() {
        return System.currentTimeMillis();
    }

    private long handleMovedBackwards(long currStmp) {
        basicSequence += stepSize;
        if (basicSequence == MAX_SEQUENCE + 1) {
            basicSequence = 0;
            currStmp = getNextMill();
        }
        sequence = basicSequence;
        lastStmp = currStmp;
        return (currStmp - START_STMP) << TIMESTMP_LEFT
                | workId << WORK_LEFT
                | sequence;
    }
    // 修改处: workerId原则上上限为1024, 但是为了每台sequence服务预留一个workerId, 所以实际上workerId上限为512
    private static final long WORKER_ID_MAX_VALUE = 1L << WORKER_ID_BITS >> 1;

    /**
     * 保留workerId和lastTime, 以及备用workerId和其对应的lastTime
     */
    private static Map<Long, Long> workerIdLastTimeMap = new ConcurrentHashMap<>();

    /**
     * Generate key. 考虑时钟回拨, 与sharding-jdbc源码的区别就在这里
     * 缺陷: 如果连续两次时钟回拨, 可能还是会有问题, 但是这种概率极低极低
     */

//    public synchronized Number generateKey() {
//        long currentMillis = System.currentTimeMillis();
//
//        // 当发生时钟回拨时
//        if (lastTime > currentMillis){
//            // 如果时钟回拨在可接受范围内, 等待即可
//            if (lastTime - currentMillis < MAX_BACKWARD_MS){
//                try {
//                    Thread.sleep(lastTime - currentMillis);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }else {
//                // 如果时钟回拨太多, 那么换备用workerId尝试
//
//                // 当前workerId和备用workerId的值的差值为512
//                long interval = 512L;
//                // 发生时钟回拨时, 计算备用workerId[如果当前workerId小于512,
//                // 那么备用workerId=workerId+512; 否则备用workerId=workerId-512, 两个workerId轮换用]
//                if (MyKeyGenerator.workerId >= interval) {
//                    MyKeyGenerator.workerId = MyKeyGenerator.workerId - interval;
//                } else {
//                    MyKeyGenerator.workerId = MyKeyGenerator.workerId + interval;
//                }
//
//                // 取得备用workerId的lastTime
//                Long tempTime = workerIdLastTimeMap.get(MyKeyGenerator.workerId);
//                lastTime = tempTime==null?0L:tempTime;
//                // 如果在备用workerId也处于过去的时钟, 那么抛出异常
//                // [这里也可以增加时钟回拨是否超过MAX_BACKWARD_MS的判断]
//                Preconditions.checkState(lastTime <= currentMillis, "Clock is moving backwards, last time is %d milliseconds, current time is %d milliseconds", lastTime, currentMillis);
//                // 备用workerId上也处于时钟回拨范围内的逻辑还可以优化: 比如摘掉当前节点. 运维通过监控发现问题并修复时钟回拨
//            }
//        }
//
//        // 如果和最后一次请求处于同一毫秒, 那么sequence+1
//        if (lastTime == currentMillis) {
//            if (0L == (sequence = ++sequence & SEQUENCE_MASK)) {
//                currentMillis = waitUntilNextTime(currentMillis);
//            }
//        } else {
//            // 如果是一个更近的时间戳, 那么sequence归零
//            sequence = 0;
//        }
//
//        lastTime = currentMillis;
//        // 更新map中保存的workerId对应的lastTime
//        workerIdLastTimeMap.put(MyKeyGenerator.workerId, lastTime);
//
//        if (log.isDebugEnabled()) {
//            log.debug("{}-{}-{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(lastTime)), workerId, sequence);
//        }
//        System.out.println(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(lastTime))
//                +" -- "+workerId+" -- "+sequence+" -- "+workerIdLastTimeMap);
//        return ((currentMillis - EPOCH) << TIMESTAMP_LEFT_SHIFT_BITS) | (workerId << WORKER_ID_LEFT_SHIFT_BITS) | sequence;
//    }

}
