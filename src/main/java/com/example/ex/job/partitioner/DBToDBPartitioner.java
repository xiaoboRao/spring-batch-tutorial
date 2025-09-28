package com.example.ex.job.partitioner;

import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;

import java.util.HashMap;
import java.util.Map;

// 分区器设置，将从步骤需要的 from to range 三个参数设置到步骤上下文中
public class DBToDBPartitioner implements Partitioner {
    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        String text = "----DBToDBPartitioner---第%s分区-----开始：%s---结束：%s---数据量：%s--------------";
        Map<String, ExecutionContext> map = new HashMap<>();
        int from =1;
        int to = 10000;
        int range = 10000;
        for (int i = 0; i < gridSize; i++) {
            System.out.println(String.format(text, i, from, to, (to - from + 1)));
            ExecutionContext ex = new ExecutionContext();
            ex.put("from", from);
            ex.put("to", to);
            ex.put("range", range);
            to += range;
            from += range;

            map.put("partitioner_" + i, ex);
        }
        return map;
    }
}
