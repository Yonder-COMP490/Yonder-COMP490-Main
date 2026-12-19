package com.yonder.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yonder.backend.models.Profile;

/**
 * Class name: ProfileRepository
 * Date: 12/04/2026
 * Programmer: Christian Bartle
 * 
 * Description: Handles database access for Profile records using Spring data.
 * Maps rows from the profile table to profile objects and inserts new profiles when an user is created(each user has one linked profile).
 *
 * Functions:
 * - Prior pre-refactor functions are no longer needed, as it inherits Save and FindbyId from JpaRepository. This one actually updates the database too, if we load a profile object, modify it then save it, it will alter the database row. (prior implementation was incomplete, lacked the update). 
} 
 * */


public interface ProfileRepository extends JpaRepository<Profile, Long> {
    //It inherits Save and FindbyId from JpaRepository. This one actually updates the database too, if we load a profile object, modify it then save it, it will alter the database row.

}
