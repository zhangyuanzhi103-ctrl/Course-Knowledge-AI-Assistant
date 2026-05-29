package com.example.aiqa.mapper;

import com.example.aiqa.entity.ChatRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatRecordMapper {

    @Insert("insert into chat_record(question, answer, create_time, chat_type, duration_ms) " +
            "values(#{question}, #{answer}, #{createTime}, #{chatType}, #{durationMs})")
    void insert(ChatRecord chatRecord);

    @Select("select id, question, answer, create_time, chat_type, duration_ms from chat_record order by create_time desc")
    List<ChatRecord> findAll();

    @Select("select id, question, answer, create_time, chat_type, duration_ms " +
            "from chat_record order by create_time desc limit 10")
    List<ChatRecord> findRecent();
}