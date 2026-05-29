package com.example.aiqa.mapper;

import com.example.aiqa.entity.KnowledgeDocument;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper {

    @Insert("insert into knowledge_document(file_name, content, create_time) " +
            "values(#{fileName}, #{content}, #{createTime})")
    void insert(KnowledgeDocument document);

    @Select("select id, file_name, content, create_time from knowledge_document order by create_time desc")
    List<KnowledgeDocument> findAll();

    @Select("select id, file_name, content, create_time from knowledge_document where id = #{id}")
    KnowledgeDocument findById(Long id);

    @Delete("delete from knowledge_document where id = #{id}")
    int deleteById(Long id);
}