package iris.ascendcs.eshopkart.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import iris.ascendcs.eshopkart.userservice.model.dao.ProfileDetail;

@Repository
public interface ProfileDetailRepository extends JpaRepository<ProfileDetail, Long> {
	List<ProfileDetail> findByUserId(long userId);
}
