package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.Block;

public interface BlockRepository extends JpaRepository<Block, String> {
}
