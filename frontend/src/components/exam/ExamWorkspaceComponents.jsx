
import { Check, Clock } from 'lucide-react';
import { formatDurationSeconds } from '../../hooks/useCountdown';
import './ExamWorkspace.css';

export function ExamTimer({ secondsLeft }) {
  const isCritical = secondsLeft !== null && secondsLeft <= 60;
  const isWarning =
    secondsLeft !== null && secondsLeft > 60 && secondsLeft <= 300;

  return (
    <div
      className={`exam-timer-pill ${isCritical ? 'is-critical' : isWarning ? 'is-warning' : ''}`}
      aria-live="polite"
    >
      <Clock size={16} />
      <span>
        {secondsLeft === null
          ? '--:--'
          : formatDurationSeconds(secondsLeft)}
      </span>
    </div>
  );
}

const OPTION_KEYS = [
  { key: 'A', field: 'optionA' },
  { key: 'B', field: 'optionB' },
  { key: 'C', field: 'optionC' },
  { key: 'D', field: 'optionD' },
];

export function QuestionCard({
  question,
  index,
  total,
  selectedOption,
  saveState,
  onSelectOption,
}) {
  const topic = question.topic?.trim() || 'Uncategorized';
  const difficulty = question.difficulty || 'MEDIUM';

  return (
    <div className="card card-padded exam-question-card">
      <div className="exam-question-meta">
        <span className="badge badge-primary">
          Question {index + 1} of {total}
        </span>

        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          {saveState === 'saving' ? (
            <span className="save-status is-saving">
              Saving answer...
            </span>
          ) : saveState === 'saved' ? (
            <span className="save-status is-saved">
              <Check size={14} />
              Saved to server
            </span>
          ) : saveState === 'error' ? (
            <span className="save-status is-error">
              Failed to save — click option to retry
            </span>
          ) : null}

          <span className="badge badge-neutral">
            {question.marks} {question.marks === 1 ? 'Mark' : 'Marks'}
          </span>
        </div>
      </div>

      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          gap: '10px',
          marginTop: '16px',
          marginBottom: '16px',
        }}
      >
        <span className="badge badge-neutral">
          Topic: {topic}
        </span>

        <span className="badge badge-primary">
          Difficulty: {difficulty}
        </span>
      </div>

      <h2 className="exam-question-text">
        {question.questionText}
      </h2>

      <div
        className="exam-options-list"
        role="radiogroup"
        aria-label={`Question ${index + 1} options`}
      >
        {OPTION_KEYS.map(({ key, field }) => {
          const isSelected = selectedOption === key;

          return (
            <button
              key={key}
              type="button"
              role="radio"
              aria-checked={isSelected}
              className={`exam-option-btn ${isSelected ? 'is-selected' : ''}`}
              onClick={() =>
                onSelectOption(question.questionId, key)
              }
            >
              <span className="exam-option-letter">{key}</span>
              <span className="exam-option-label">
                {question[field]}
              </span>
            </button>
          );
        })}
      </div>
    </div>
  );
}

export function QuestionNavigator({
  questions,
  currentIndex,
  answers,
  onJumpTo,
  onRequestSubmit,
  submitting,
}) {
  const answeredCount = questions.filter(
    (q) => Boolean(answers[q.questionId])
  ).length;

  const unansweredCount = questions.length - answeredCount;

  return (
    <aside className="card card-padded exam-navigator">
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          marginBottom: '12px',
        }}
      >
        <h3 style={{ fontSize: '15px', fontWeight: 700 }}>
          Question Palette
        </h3>

        <span
          style={{
            fontSize: '12.5px',
            fontWeight: 600,
            color: 'var(--color-ink-500)',
          }}
        >
          {answeredCount}/{questions.length} Answered
        </span>
      </div>

      <div className="exam-palette-grid">
        {questions.map((q, idx) => {
          const isCurrent = idx === currentIndex;
          const isAnswered = Boolean(answers[q.questionId]);

          return (
            <button
              key={q.questionId}
              type="button"
              className={`exam-palette-btn ${isCurrent ? 'is-current' : ''} ${
                isAnswered ? 'is-answered' : ''
              }`}
              onClick={() => onJumpTo(idx)}
              aria-label={`Go to question ${idx + 1}${isAnswered ? ' (answered)' : ''}`}
            >
              {idx + 1}
            </button>
          );
        })}
      </div>

      <div className="exam-palette-legend">
        <span className="legend-item">
          <span className="legend-dot is-current" /> Current
        </span>

        <span className="legend-item">
          <span className="legend-dot is-answered" /> Answered ({answeredCount})
        </span>

        <span className="legend-item">
          <span className="legend-dot" /> Unanswered ({unansweredCount})
        </span>
      </div>

      <button
        type="button"
        className="btn btn-primary"
        style={{ width: '100%', marginTop: '18px' }}
        onClick={onRequestSubmit}
        disabled={submitting}
      >
        {submitting ? 'Submitting...' : 'Submit Examination'}
      </button>
    </aside>
  );
}
