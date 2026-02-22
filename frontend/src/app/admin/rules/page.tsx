'use client';

import { useEffect, useState, useCallback } from 'react';
import Link from 'next/link';

interface ScoringDimension {
  name: string;
  label: string;
  weight: number;
  feature: string | null;
  scoringMethod: string;
  idealValue?: number;
  penalty?: number;
  threshold?: number;
  thresholdDirection?: string;
  highScore?: number;
  lowScore?: number;
  fixedScore?: number;
  ranges?: Array<{ min: number; max: number; score: number; label: string }>;
  conditions?: Array<{
    fieldConditions: Array<{ feature: string; operator: string; value?: number; values?: string[] }>;
    score: number;
    label: string;
  }>;
}

interface ScoreRuleConfig {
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

interface ScoreRule {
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
}

const API = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

const STATUS_MAP: Record<string, { label: string; bg: string; text: string }> = {
  champion:   { label: '冠军',   bg: 'bg-green-100', text: 'text-green-700' },
  challenger: { label: '挑战者', bg: 'bg-yellow-100', text: 'text-yellow-700' },
  draft:      { label: '草稿',   bg: 'bg-gray-100',  text: 'text-gray-600' },
  archived:   { label: '归档',   bg: 'bg-red-100',   text: 'text-red-600' },
};

const METHOD_LABELS: Record<string, string> = {
  deviation: '偏差法',
  range: '区间法',
  threshold: '阈值法',
  fixed: '固定分',
  compound: '复合条件',
};

export default function RuleEditorPage() {
  const [rules, setRules] = useState<ScoreRule[]>([]);
  const [selected, setSelected] = useState<ScoreRule | null>(null);
  const [config, setConfig] = useState<ScoreRuleConfig | null>(null);
  const [editingDim, setEditingDim] = useState<number | null>(null);
  const [saving, setSaving] = useState(false);
  const [view, setView] = useState<'tree' | 'table'>('tree');

  const fetchRules = useCallback(async () => {
    try {
      const res = await fetch(`${API}/api/v1/rules`);
      const data = await res.json();
      if (data.code === 200) setRules(data.data || []);
    } catch (err) {
      console.error('加载规则失败:', err);
    }
  }, []);

  useEffect(() => { fetchRules(); }, [fetchRules]);

  const selectRule = (rule: ScoreRule) => {
    setSelected(rule);
    setConfig(JSON.parse(rule.configJson));
    setEditingDim(null);
  };

  const handleSave = async () => {
    if (!selected || !config) return;
    setSaving(true);
    try {
      await fetch(`${API}/api/v1/rules/${selected.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(config),
      });
      await fetchRules();
    } catch (err) {
      console.error('保存失败:', err);
    } finally {
      setSaving(false);
    }
  };

  const handlePromote = async (ruleId: number) => {
    if (!confirm('确定将此规则提升为冠军模型？当前冠军将被归档。')) return;
    await fetch(`${API}/api/v1/rules/${ruleId}/promote`, { method: 'POST' });
    await fetchRules();
  };

  const updateDimension = (index: number, field: string, value: unknown) => {
    if (!config) return;
    const dims = [...config.dimensions];
    dims[index] = { ...dims[index], [field]: value };
    setConfig({ ...config, dimensions: dims });
  };

  const totalWeight = config?.dimensions.reduce((sum, d) => sum + d.weight, 0) || 0;

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b px-6 py-4 flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Link href="/" className="text-gray-400 hover:text-purple-500 text-sm">← 返回首页</Link>
          <h1 className="text-xl font-bold text-gray-800">评分规则管理</h1>
          <span className="text-xs text-gray-400">(决策引擎可视化编辑器)</span>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={() => setView('tree')}
            className={`px-3 py-1.5 text-sm rounded-lg ${view === 'tree' ? 'bg-purple-100 text-purple-700' : 'text-gray-500'}`}
          >
            评分树
          </button>
          <button
            onClick={() => setView('table')}
            className={`px-3 py-1.5 text-sm rounded-lg ${view === 'table' ? 'bg-purple-100 text-purple-700' : 'text-gray-500'}`}
          >
            评分表
          </button>
        </div>
      </header>

      <div className="flex h-[calc(100vh-65px)]">
        {/* Sidebar - Rule List */}
        <aside className="w-72 bg-white border-r overflow-y-auto">
          <div className="p-4">
            <h2 className="text-sm font-medium text-gray-500 mb-3">所有规则版本</h2>
            <div className="space-y-2">
              {rules.map((rule) => {
                const st = STATUS_MAP[rule.status] || STATUS_MAP.draft;
                return (
                  <div
                    key={rule.id}
                    onClick={() => selectRule(rule)}
                    className={`p-3 rounded-xl cursor-pointer transition-all border
                      ${selected?.id === rule.id ? 'border-purple-400 bg-purple-50' : 'border-transparent hover:bg-gray-50'}`}
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-medium text-gray-800">{rule.typeName}</span>
                      <span className={`text-xs px-2 py-0.5 rounded-full ${st.bg} ${st.text}`}>
                        {st.label}
                      </span>
                    </div>
                    <div className="text-xs text-gray-400 mt-1">
                      v{rule.version} | 流量 {rule.trafficPercent}%
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </aside>

        {/* Main - Rule Editor */}
        <main className="flex-1 overflow-y-auto p-6">
          {!config ? (
            <div className="flex items-center justify-center h-full text-gray-400">
              ← 选择一个规则开始编辑
            </div>
          ) : view === 'tree' ? (
            /* ======== 评分树视图 ======== */
            <div>
              {/* Type Info */}
              <div className="flex items-center gap-4 mb-6">
                <span className="text-4xl">{config.emoji}</span>
                <div>
                  <h2 className="text-2xl font-bold text-gray-800">{config.typeName}</h2>
                  <p className="text-sm text-gray-500">{config.description}</p>
                </div>
                <div className="ml-auto flex gap-2">
                  {selected?.status === 'challenger' && (
                    <button
                      onClick={() => selected && handlePromote(selected.id)}
                      className="px-4 py-2 bg-green-500 text-white text-sm rounded-lg hover:bg-green-600"
                    >
                      提升为冠军
                    </button>
                  )}
                  <button
                    onClick={handleSave}
                    disabled={saving}
                    className="px-4 py-2 bg-purple-600 text-white text-sm rounded-lg hover:bg-purple-700 disabled:bg-gray-400"
                  >
                    {saving ? '保存中...' : '保存修改'}
                  </button>
                </div>
              </div>

              {/* Weight Check */}
              <div className={`text-sm mb-4 ${Math.abs(totalWeight - 1) < 0.01 ? 'text-green-600' : 'text-red-500'}`}>
                权重总和: {(totalWeight * 100).toFixed(0)}%
                {Math.abs(totalWeight - 1) >= 0.01 && ' (应为100%)'}
              </div>

              {/* Score Tree */}
              <div className="relative">
                {/* Root Node */}
                <div className="flex justify-center mb-8">
                  <div
                    className="px-6 py-3 rounded-2xl text-white font-bold text-lg shadow-lg"
                    style={{ backgroundColor: config.color }}
                  >
                    {config.typeName} 总分
                  </div>
                </div>

                {/* Dimension Nodes */}
                <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                  {config.dimensions.map((dim, idx) => (
                    <div
                      key={dim.name}
                      onClick={() => setEditingDim(editingDim === idx ? null : idx)}
                      className={`bg-white rounded-xl p-4 border-2 cursor-pointer transition-all hover:shadow-md
                        ${editingDim === idx ? 'border-purple-400 shadow-lg' : 'border-gray-100'}`}
                    >
                      {/* Connector Line */}
                      <div className="flex items-center justify-between mb-2">
                        <span className="font-medium text-gray-800">{dim.label}</span>
                        <span className="text-xs px-2 py-0.5 rounded-full bg-purple-100 text-purple-700">
                          {(dim.weight * 100).toFixed(0)}%
                        </span>
                      </div>
                      <div className="text-xs text-gray-500">
                        {METHOD_LABELS[dim.scoringMethod] || dim.scoringMethod}
                        {dim.feature && <span className="ml-1 text-gray-400">({dim.feature})</span>}
                      </div>
                      {dim.scoringMethod === 'deviation' && (
                        <div className="text-xs text-gray-400 mt-1">
                          理想值: {dim.idealValue} | 惩罚系数: {dim.penalty}
                        </div>
                      )}
                      {dim.scoringMethod === 'threshold' && (
                        <div className="text-xs text-gray-400 mt-1">
                          阈值: {dim.thresholdDirection === 'lt' ? '<' : '>'}{dim.threshold}
                          → {dim.highScore}/{dim.lowScore}
                        </div>
                      )}
                      {dim.scoringMethod === 'fixed' && (
                        <div className="text-xs text-gray-400 mt-1">
                          固定分: {dim.fixedScore}
                        </div>
                      )}

                      {/* Edit Panel */}
                      {editingDim === idx && (
                        <div className="mt-4 pt-4 border-t space-y-3" onClick={(e) => e.stopPropagation()}>
                          <div>
                            <label className="text-xs text-gray-500">权重</label>
                            <input
                              type="number" step="0.05" min="0" max="1"
                              value={dim.weight}
                              onChange={(e) => updateDimension(idx, 'weight', parseFloat(e.target.value) || 0)}
                              className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                            />
                          </div>
                          {dim.scoringMethod === 'deviation' && (
                            <>
                              <div>
                                <label className="text-xs text-gray-500">理想值</label>
                                <input
                                  type="number" step="0.01"
                                  value={dim.idealValue ?? 0}
                                  onChange={(e) => updateDimension(idx, 'idealValue', parseFloat(e.target.value) || 0)}
                                  className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                                />
                              </div>
                              <div>
                                <label className="text-xs text-gray-500">惩罚系数</label>
                                <input
                                  type="number" step="0.1"
                                  value={dim.penalty ?? 0}
                                  onChange={(e) => updateDimension(idx, 'penalty', parseFloat(e.target.value) || 0)}
                                  className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                                />
                              </div>
                            </>
                          )}
                          {dim.scoringMethod === 'threshold' && (
                            <>
                              <div>
                                <label className="text-xs text-gray-500">阈值</label>
                                <input
                                  type="number" step="0.01"
                                  value={dim.threshold ?? 0}
                                  onChange={(e) => updateDimension(idx, 'threshold', parseFloat(e.target.value) || 0)}
                                  className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                                />
                              </div>
                              <div className="flex gap-2">
                                <div className="flex-1">
                                  <label className="text-xs text-gray-500">满足分</label>
                                  <input
                                    type="number" step="0.5"
                                    value={dim.highScore ?? 10}
                                    onChange={(e) => updateDimension(idx, 'highScore', parseFloat(e.target.value) || 0)}
                                    className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                                  />
                                </div>
                                <div className="flex-1">
                                  <label className="text-xs text-gray-500">不满足分</label>
                                  <input
                                    type="number" step="0.5"
                                    value={dim.lowScore ?? 6}
                                    onChange={(e) => updateDimension(idx, 'lowScore', parseFloat(e.target.value) || 0)}
                                    className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                                  />
                                </div>
                              </div>
                            </>
                          )}
                          {dim.scoringMethod === 'fixed' && (
                            <div>
                              <label className="text-xs text-gray-500">固定分数</label>
                              <input
                                type="number" step="0.5"
                                value={dim.fixedScore ?? 7.5}
                                onChange={(e) => updateDimension(idx, 'fixedScore', parseFloat(e.target.value) || 0)}
                                className="w-full mt-1 px-3 py-1.5 border rounded-lg text-sm"
                              />
                            </div>
                          )}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          ) : (
            /* ======== 评分表视图 ======== */
            <div>
              <div className="flex items-center gap-4 mb-6">
                <span className="text-4xl">{config.emoji}</span>
                <h2 className="text-2xl font-bold text-gray-800">{config.typeName} - 评分决策表</h2>
                <button
                  onClick={handleSave}
                  disabled={saving}
                  className="ml-auto px-4 py-2 bg-purple-600 text-white text-sm rounded-lg hover:bg-purple-700 disabled:bg-gray-400"
                >
                  {saving ? '保存中...' : '保存修改'}
                </button>
              </div>

              <div className="bg-white rounded-xl overflow-hidden shadow-md">
                <table className="w-full text-sm">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-4 py-3 text-left text-gray-600">维度</th>
                      <th className="px-4 py-3 text-left text-gray-600">字段</th>
                      <th className="px-4 py-3 text-left text-gray-600">评分方法</th>
                      <th className="px-4 py-3 text-center text-gray-600">权重</th>
                      <th className="px-4 py-3 text-left text-gray-600">参数</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y">
                    {config.dimensions.map((dim, idx) => (
                      <tr
                        key={dim.name}
                        className="hover:bg-purple-50/50 cursor-pointer"
                        onClick={() => setEditingDim(editingDim === idx ? null : idx)}
                      >
                        <td className="px-4 py-3 font-medium text-gray-800">{dim.label}</td>
                        <td className="px-4 py-3 text-gray-500 font-mono text-xs">{dim.feature || '-'}</td>
                        <td className="px-4 py-3">
                          <span className="px-2 py-0.5 rounded-full text-xs bg-blue-100 text-blue-700">
                            {METHOD_LABELS[dim.scoringMethod]}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-center">
                          <span className="font-medium text-purple-700">{(dim.weight * 100).toFixed(0)}%</span>
                        </td>
                        <td className="px-4 py-3 text-xs text-gray-500">
                          {dim.scoringMethod === 'deviation' && `理想值=${dim.idealValue}, 惩罚=${dim.penalty}`}
                          {dim.scoringMethod === 'threshold' && `${dim.thresholdDirection === 'lt' ? '<' : '>'}${dim.threshold} → ${dim.highScore}/${dim.lowScore}`}
                          {dim.scoringMethod === 'fixed' && `固定=${dim.fixedScore}`}
                          {dim.scoringMethod === 'compound' && `${dim.conditions?.length || 0}个条件`}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                  <tfoot className="bg-gray-50">
                    <tr>
                      <td colSpan={3} className="px-4 py-3 font-medium text-gray-600 text-right">权重总和</td>
                      <td className={`px-4 py-3 text-center font-bold ${Math.abs(totalWeight - 1) < 0.01 ? 'text-green-600' : 'text-red-500'}`}>
                        {(totalWeight * 100).toFixed(0)}%
                      </td>
                      <td />
                    </tr>
                  </tfoot>
                </table>
              </div>

              {/* Formula Preview */}
              <div className="mt-6 bg-white rounded-xl p-6 shadow-md">
                <h3 className="font-medium text-gray-800 mb-3">评分公式预览</h3>
                <div className="font-mono text-sm text-gray-600 bg-gray-50 p-4 rounded-lg overflow-x-auto">
                  <span className="text-purple-700 font-bold">{config.typeName}总分</span> ={' '}
                  {config.dimensions.map((dim, i) => (
                    <span key={dim.name}>
                      {i > 0 && <span className="text-gray-400"> + </span>}
                      <span className="text-blue-600">{dim.label}</span>
                      <span className="text-gray-400">×</span>
                      <span className="text-green-600">{(dim.weight * 100).toFixed(0)}%</span>
                    </span>
                  ))}
                </div>
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}
