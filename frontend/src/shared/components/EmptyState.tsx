interface EmptyStateProps {
  title?: string
  description?: string
  action?: React.ReactNode
}

export const EmptyState = ({ 
  title = 'No data available', 
  description = 'There is no data to display at this time.',
  action 
}: EmptyStateProps) => {
  return (
    <div className="flex flex-col items-center justify-center min-h-[200px] p-8 text-center">
      <p className="text-lg font-semibold text-foreground mb-2">{title}</p>
      <p className="text-sm text-muted-foreground mb-4">{description}</p>
      {action && <div>{action}</div>}
    </div>
  )
}

