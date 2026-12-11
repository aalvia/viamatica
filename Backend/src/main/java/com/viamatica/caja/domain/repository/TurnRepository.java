package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.AttentionType;
import com.viamatica.caja.domain.model.Turn;

public interface TurnRepository {

	Turn generate(long attentionTypeId);

	Optional<Turn> findById(long id);

	List<Turn> findAll();

	Turn save(Turn turn);

	List<AttentionType> findAttentionTypes();

	Optional<AttentionType> findAttentionType(long id);

	Attention saveAttention(Attention attention);

	java.util.Optional<Attention> findAttentionById(long id);

	Optional<Attention> findAttentionByTurn(long turnId);

	List<Attention> findAttentions();

	List<Attention> findAttentionsByClient(long clientId);
}
