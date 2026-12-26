package com.example.Notification_service.repos;

import com.example.Notification_service.entities.DltEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DltEventRepo extends JpaRepository<DltEvent,String> {

}
