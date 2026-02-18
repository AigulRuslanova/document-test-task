package com.example.document.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

@Entity
@Table(name = "document_history")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DocumentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "document_history_id_seq")
    @SequenceGenerator(name = "document_history_id_seq", sequenceName = "document_history_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "initiator", nullable = false, updatable = false)
    private String initiator;

    @CreationTimestamp
    @Column(name = "action_time", nullable = false, updatable = false)
    private ZonedDateTime actionTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, updatable = false)
    private DocumentAction action;

    @Column(name = "comment", updatable = false)
    private String comment;

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false, updatable = false)
    private Document document;

}
