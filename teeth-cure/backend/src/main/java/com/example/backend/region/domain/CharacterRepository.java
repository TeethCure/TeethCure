package com.example.backend.region.domain;


import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.CharacterExceptionCode;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {

    List<Character> findByRegion_RegionId(Long regionId);

    default Character getByCharacterId(Long characterId) {
        return findByCharacterId(characterId).orElseThrow(
                () -> new GlobalException(CharacterExceptionCode.CHARACTER_NOT_FOUND));
    }

    Optional<Character> findByCharacterId(Long characterId);

    default Character getByIsDefaultTrue() {
        return findByIsDefaultTrue().orElseThrow(
                () -> new GlobalException(CharacterExceptionCode.CHARACTER_NOT_FOUND));
    }

    Optional<Character> findByIsDefaultTrue();
}
