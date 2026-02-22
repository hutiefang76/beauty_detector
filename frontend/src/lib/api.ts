import axios from 'axios';

const api = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.response.use(
  (res) => res.data,
  (err) => {
    console.error('API Error:', err);
    return Promise.reject(err);
  }
);

export interface FeaturesData {
  faceRatio: number;
  faceShape?: string;
  upperRatio: number;
  midRatio: number;
  lowerRatio: number;
  santingDeviation?: number;
  eyeRatio: number;
  eyeType?: string;
  eyeDistRatio: number;
  eyeDistType?: string;
  eyeAngle: number;
  noseEyeRatio: number;
  noseType?: string;
  lipThickness: number;
  lipType?: string;
  mouthPupilRatio?: number;
  browEyeDist?: number;
  jawAngle: number;
  symmetry: number;
  featureAreaRatio?: number;
}

export interface AnalysisRequest {
  imageBase64?: string;
  features: FeaturesData;
}

export interface TypeMatchResult {
  mainType: string;
  mainTypeName: string;
  mainScore: number;
  subType?: string;
  subTypeName?: string;
  subScore?: number;
  emoji: string;
  description: string;
  tags: string[];
  color: string;
  allTypeScores: Record<string, number>;
}

export interface AnalysisResponse {
  analysisId: number;
  gender: string;
  age: number;
  beautyType: TypeMatchResult;
  totalScore: number;
  dimensionScores: Record<string, number>;
  detailedAnalysis: unknown;
  suggestions: Array<{ title: string; content: string }>;
}

export interface ScoreRuleConfig {
  typeCode: string;
  typeName: string;
  version: string;
  status: string;
  emoji: string;
  description: string;
  tags: string[];
  color: string;
  trafficPercent: number;
  dimensions: ScoringDimension[];
}

export interface ScoringDimension {
  name: string;
  label: string;
  weight: number;
  feature: string | null;
  scoringMethod: 'deviation' | 'range' | 'threshold' | 'fixed' | 'compound';
  idealValue?: number;
  penalty?: number;
  threshold?: number;
  thresholdDirection?: 'gt' | 'lt';
  highScore?: number;
  lowScore?: number;
  fixedScore?: number;
  ranges?: Array<{ min: number; max: number; score: number; label: string }>;
  conditions?: Array<{
    fieldConditions: Array<{
      feature: string;
      operator: string;
      value?: number;
      values?: string[];
    }>;
    score: number;
    label: string;
  }>;
}

export interface ScoreRule {
  id: number;
  typeCode: string;
  typeName: string;
  version: string;
  status: string;
  trafficPercent: number;
  configJson: string;
  createdBy: string;
  remark: string;
  createTime: string;
  updateTime: string;
}

// Analysis API
export const analyzeImage = (data: AnalysisRequest) =>
  api.post<unknown, { data: AnalysisResponse }>('/api/v1/analysis/analyze', data);

export const getAnalysis = (id: number) =>
  api.get<unknown, { data: AnalysisResponse }>(`/api/v1/analysis/${id}`);

// Score Rule API
export const getAllRules = () =>
  api.get<unknown, { data: ScoreRule[] }>('/api/v1/rules');

export const getRulesByType = (typeCode: string) =>
  api.get<unknown, { data: ScoreRule[] }>(`/api/v1/rules/type/${typeCode}`);

export const getChampionConfig = (typeCode: string) =>
  api.get<unknown, { data: ScoreRuleConfig }>(`/api/v1/rules/champion/${typeCode}`);

export const getAllChampions = () =>
  api.get<unknown, { data: ScoreRuleConfig[] }>('/api/v1/rules/champions');

export const createRule = (config: ScoreRuleConfig, createdBy = 'admin', remark = '') =>
  api.post<unknown, { data: ScoreRule }>(`/api/v1/rules?createdBy=${createdBy}&remark=${remark}`, config);

export const updateRule = (ruleId: number, config: ScoreRuleConfig, remark = '') =>
  api.put<unknown, { data: ScoreRule }>(`/api/v1/rules/${ruleId}?remark=${remark}`, config);

export const promoteRule = (ruleId: number) =>
  api.post<unknown, { data: void }>(`/api/v1/rules/${ruleId}/promote`);

export const archiveRule = (ruleId: number) =>
  api.post<unknown, { data: void }>(`/api/v1/rules/${ruleId}/archive`);

export default api;
