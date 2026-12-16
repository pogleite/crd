package pogleite.crud.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pogleite.crud.model.Entity;
import pogleite.crud.repo.EntityRepo;

import lombok.extern.java.Log;

@Log
@Service
public class EntityService {

	@Autowired
	private EntityRepo entityRepo; 
	
	public Entity get(Long id) {
		return entityRepo.getOne(id);
	}
	
	public Entity save(Entity entity) {
		entity = entityRepo.save(entity);
		return entity;
	}
	

	
}
