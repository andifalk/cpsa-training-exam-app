export type QuestionType = 'A'|'P'|'K';
export interface AnswerOption { id: string; text: string }
export interface PublicQuestion { number: number; id: string; type: QuestionType; points: number; pick?: number; text: string; labels: string[]; options: AnswerOption[]; revealedCorrect?: string[] | Record<string,string> | null }
export interface SessionState { currentQuestion: PublicQuestion | null; phase: string; answered: boolean }
export interface AdminState { currentQuestionNumber?: number | null; phase: string; submitted: number; users: number }
export interface Bucket { key: string; label: string; count: number; correct: boolean }
export interface Distribution { questionNumber: number; type: QuestionType; labels: string[]; buckets: Bucket[] }
export interface UserDto { username: string; roles: string[] }
