package pogleite.crud.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import pogleite.crud.model.Entity;

@Repository
public interface EntityRepo extends JpaRepository<Entity, Long>, QuerydslPredicateExecutor<Entity> {

	
	
}
