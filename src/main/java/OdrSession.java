import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.User;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class OdrSession {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="case_id", nullable = false)
	private Case courtCase;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "mediator_id")
	private User mediator;
	
	@Enumerated(EnumType.STRING)
	private SessionType sessionType;
	
	@Enumerated(EnumType.STRING)
	@Builder.Default
	private SessionStatus status=SessionStatus.INITIATED;
	
	private String sessionLink;
	
	private String sessionNotes;
	
	private String settlementTerms;
	
	private String settlementDocumentPath;
	
	private LocalDateTime startedAt;
	
	private LocalDateTime endedAt;
	
	private LocalDateTime nextSessionAt;
	
	@Builder.Default
	private Boolean partyOneAgreed=false;
	
	@Builder.Default
	private Boolean partyTwoAgreed=false;
	
	@CreationTimestamp
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	private LocalDateTime updatedAt;
	
	public enum SessionType{
		CHAT, VIDEO, HYBRID
	}
	
	public enum SessionStatus{
		INITIATED, IN_PROGRESS, AWAITING_CONFIRMATION, SETTLED, FAILED,
		ESCALATED_TO_COURT
	}
	
}
