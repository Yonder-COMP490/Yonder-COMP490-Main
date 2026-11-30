package com.yonder.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yonder.backend.models.Profile2;

public interface Profile2Repository extends JpaRepository<Profile2, Long> {
    //It inherits Save and FindbyId from JpaRepository. This one actually updates the database too, if we load a profile object, modify it then save it, it will alter the database row.

}
