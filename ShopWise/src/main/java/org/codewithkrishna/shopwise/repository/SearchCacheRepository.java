package org.codewithkrishna.shopwise.repository;

import org.codewithkrishna.shopwise.entity.SearchCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SearchCacheRepository
        extends JpaRepository<SearchCache, String> {

}