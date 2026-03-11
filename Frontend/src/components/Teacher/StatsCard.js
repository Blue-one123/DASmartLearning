const StatsCard = ({ icon: Icon, label, value, colorVariant = 'blue' }) => {
  const colorClasses = {
    blue: {
      bg: 'bg-gradient-to-br from-blue-50 to-blue-100 border-blue-200',
      iconBg: 'bg-blue-500',
      labelText: 'text-blue-600',
      valueText: 'text-blue-900',
    },
    green: {
      bg: 'bg-gradient-to-br from-green-50 to-green-100 border-green-200',
      iconBg: 'bg-green-500',
      labelText: 'text-green-600',
      valueText: 'text-green-900',
    },
    purple: {
      bg: 'bg-gradient-to-br from-purple-50 to-purple-100 border-purple-200',
      iconBg: 'bg-purple-500',
      labelText: 'text-purple-600',
      valueText: 'text-purple-900',
    },
    orange: {
      bg: 'bg-gradient-to-br from-orange-50 to-orange-100 border-orange-200',
      iconBg: 'bg-orange-500',
      labelText: 'text-orange-600',
      valueText: 'text-orange-900',
    },
    red: {
      bg: 'bg-gradient-to-br from-red-50 to-red-100 border-red-200',
      iconBg: 'bg-red-500',
      labelText: 'text-red-600',
      valueText: 'text-red-900',
    },
    yellow: {
      bg: 'bg-gradient-to-br from-yellow-50 to-yellow-100 border-yellow-200',
      iconBg: 'bg-yellow-500',
      labelText: 'text-yellow-600',
      valueText: 'text-yellow-900',
    },
  };

  const colors = colorClasses[colorVariant] || colorClasses.blue;

  return (
    <div className={`card ${colors.bg}`}>
      <div className="flex items-center space-x-3">
        <div className={`p-3 ${colors.iconBg} rounded-lg`}>
          <Icon className="w-6 h-6 text-white" />
        </div>
        <div>
          <p className={`text-sm ${colors.labelText} font-medium`}>{label}</p>
          <p className={`text-2xl font-bold ${colors.valueText}`}>{value}</p>
        </div>
      </div>
    </div>
  );
};

export default StatsCard;
