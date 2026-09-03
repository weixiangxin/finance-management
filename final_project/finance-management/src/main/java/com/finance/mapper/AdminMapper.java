package com.finance.mapper;

import com.finance.entity.Worker;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AdminMapper {
     List<Worker>selectAll(Worker worker);
     List<Worker> selectWorkers(Worker worker);
     void insertWorker(Worker worker);
     void updateByWorkerId(Worker worker);
     @Select("select * from `worker` where worker_id = #{workerId}")
     Worker selectByWorkerId(String workerId);

     @Delete("delete from `worker` where worker_id = #{workerId}")
     void deleteByWorkerId(String workerId);
}
