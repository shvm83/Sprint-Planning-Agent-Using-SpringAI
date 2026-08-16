package com.springai.ai_chatbot.repository;

import com.springai.ai_chatbot.model.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StoryRepository extends JpaRepository<UserStory, Long> {

    List<UserStory> findByStatus(String status);

    List<UserStory> findByStatusAndSprintNumberIsNull(String status);

    List<UserStory> findBySprintNumber(Integer sprintNumber);

    List<UserStory> findByPriority(String priority);
}
