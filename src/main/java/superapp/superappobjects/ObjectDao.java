package superapp.superappobjects;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ObjectDao extends JpaRepository<ObjectEntity, String> {
	public List<ObjectEntity> findAllByType(@Param("type") String type, Pageable pageable);

	public List<ObjectEntity> findAllByActive(@Param("active") boolean active, Pageable pageable);

	public List<ObjectEntity> findAllByTypeAndActive(@Param("type") String type, @Param("active") boolean active,
			Pageable pageable);

	public List<ObjectEntity> findAllByAlias(@Param("alias") String alias, Pageable pageable);

	public List<ObjectEntity> findAllByAliasAndActive(@Param("alias") String alias, @Param("active") boolean active,
			Pageable pageable);

	public List<ObjectEntity> findAllByAliasLike(@Param("aliasPatten") String aliasPatten, Pageable pageable);

	@Query(value = "SELECT * FROM object_table WHERE active = :active AND alias LIKE :aliasPatten", nativeQuery = true)
	public List<ObjectEntity> findAllByAliasLikeAndActive(@Param("aliasPatten") String aliasPatten,
			@Param("active") boolean active, Pageable pageable);

	@Query(value = "SELECT o FROM ObjectEntity o WHERE "
			+ "(:units * acos(cos(radians(:latitude)) * cos(radians(o.latitude))"
			+ " * cos(radians(o.longitude) - radians(:longitude)) + sin(radians(:latitude))"
			+ " * sin(radians(o.latitude)))) <= :distance")
	public List<ObjectEntity> findAllBylocationBetweenCurve(@Param("latitude") double lat,
			@Param("longitude") double lng, @Param("distance") double distance, @Param("units") double units,
			Pageable pageable);

	@Query(value = "SELECT o FROM ObjectEntity o WHERE "
			+ "(:units * acos(cos(radians(:latitude)) * cos(radians(o.latitude))"
			+ " * cos(radians(o.longitude) - radians(:longitude)) + sin(radians(:latitude))"
			+ " * sin(radians(o.latitude)))) <= :distance AND active = :active")
	public List<ObjectEntity> findAllBylocationBetweenCurveAndActive(@Param("latitude") double lat,
			@Param("longitude") double lng, @Param("distance") double distance, @Param("units") double units,
			@Param("active") boolean active, Pageable pageable);

	// finds a distance between a earth curve with kilometer or miles
	@Query(value = "SELECT o FROM ObjectEntity o WHERE "
			+ "POWER(o.latitude - :latitude, 2) + POWER(o.longitude - :longitude, 2)" + " <= POWER(:distance, 2)")
	public List<ObjectEntity> findAllBylocationBetween(@Param("latitude") double lat, @Param("longitude") double lng,
			@Param("distance") double distance, Pageable pageable);

	// finds a distance between a earth curve with kilometer or miles
	@Query(value = "SELECT o FROM ObjectEntity o WHERE "
			+ "POWER(o.latitude - :latitude, 2) + POWER(o.longitude - :longitude, 2)"
			+ " <= POWER(:distance, 2) AND active = :active")
	public List<ObjectEntity> findAllBylocationBetweenAndActive(@Param("latitude") double lat,
			@Param("longitude") double lng, @Param("distance") double distance, @Param("active") boolean active,
			Pageable pageable);

	public Optional<ObjectEntity> findByCreatedBy(@Param("createdBy") String createdBy);

	public Optional<ObjectEntity> findByTypeAndProjectNameAndActive(@Param("type") String type,
			@Param("projectName") String projectName, @Param("active") boolean active);

	public List<ObjectEntity> findAllByTypeAndProjectNameAndActive(@Param("type") String type,
			@Param("projectName") String projectName, @Param("active") boolean active, Pageable pageable);

	@Query(value = "SELECT * FROM object_table WHERE type = :type And active = :active AND member_list LIKE :memberList", nativeQuery = true)
	public List<ObjectEntity> findByTypeAndActiveAndByMemberListContaining(@Param("type") String type,
			@Param("active") boolean active, @Param("memberList") String member);

}
