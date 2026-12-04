import React from 'react';
import { useApp } from '../context/AppContext';
import { CheckCircle2, AlertTriangle, Info, X } from 'lucide-react';

export const Toast = () => {
  const { toast } = useApp();

  if (!toast) return null;

  const icons = {
    success: <CheckCircle2 className="w-5 h-5 text-emerald-400" />,
    warning: <AlertTriangle className="w-5 h-5 text-amber-400" />,
    info: <Info className="w-5 h-5 text-blue-400" />,
  };

  const bgColors = {
    success: 'bg-emerald-950/90 border-emerald-700 text-emerald-100',
    warning: 'bg-amber-950/90 border-amber-700 text-amber-100',
    info: 'bg-slate-900/90 border-blue-600 text-slate-100',
  };

  return (
    <div className="fixed bottom-6 right-6 z-50 max-w-md w-full animate-bounce-in shadow-2xl no-print">
      <div className={`flex items-start p-4 rounded-xl border backdrop-blur-md ${bgColors[toast.type] || bgColors.info}`}>
        <div className="mr-3 flex-shrink-0 mt-0.5">
          {icons[toast.type] || icons.info}
        </div>
        <div className="flex-1 text-sm font-medium">
          {toast.message}
        </div>
      </div>
    </div>
  );
};
