import React from 'react';

interface KomaLogoProps {
  size?: number;
  variant?: 'dark' | 'light';
  showWordmark?: boolean;
  compact?: boolean;
}

export const KomaLogo: React.FC<KomaLogoProps> = ({
  size = 38,
  variant = 'dark',
  showWordmark = true,
  compact = false,
}) => {
  const gradId = variant === 'dark' ? 'komaGradDark' : 'komaGradLight';
  const wordmarkColor = variant === 'dark' ? 'text-[#F8F5FF]' : 'text-[#120A21]';
  const subColor = variant === 'dark' ? 'text-[#C084FC]' : 'text-[#7E22CE]';

  return (
    <div className="flex items-center gap-3 select-none shrink-0">
      <svg
        width={size}
        height={size}
        viewBox="0 0 64 64"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        className="shrink-0 drop-shadow-[0_0_12px_rgba(168,85,247,0.45)]"
        aria-hidden="true"
      >
        <defs>
          <linearGradient id={gradId} x1="6" y1="4" x2="58" y2="60" gradientUnits="userSpaceOnUse">
            <stop offset="0%" stopColor={variant === 'dark' ? '#E9D5FF' : '#C084FC'} />
            <stop offset="48%" stopColor="#A855F7" />
            <stop offset="100%" stopColor={variant === 'dark' ? '#6D28D9' : '#4C1D95'} />
          </linearGradient>
          <linearGradient id={`${gradId}_edge`} x1="12" y1="8" x2="48" y2="56" gradientUnits="userSpaceOnUse">
            <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.85" />
            <stop offset="100%" stopColor="#A855F7" stopOpacity="0.1" />
          </linearGradient>
        </defs>
        {/* Outer geometric left pillar */}
        <path
          d="M10 8H22V56H10V8Z"
          fill={`url(#${gradId})`}
        />
        {/* Upper diagonal shard */}
        <path
          d="M25 31L46 8H58L35 33L25 31Z"
          fill={`url(#${gradId})`}
        />
        {/* Lower diagonal shard */}
        <path
          d="M26 31L36 30L58 56H44L26 31Z"
          fill={`url(#${gradId})`}
          fillOpacity="0.92"
        />
        {/* Subtle luminous facet accent */}
        <path
          d="M12 10H20V30L12 22V10Z"
          fill={`url(#${gradId}_edge)`}
          fillOpacity="0.45"
        />
        <polygon points="28,31 35,28 38,31 33,35" fill="#F5F3FF" fillOpacity="0.88" />
      </svg>

      {showWordmark && !compact && (
        <div className="flex flex-col leading-none">
          <span className={`font-display text-lg font-extrabold tracking-[0.08em] ${wordmarkColor}`}>
            KOMA
          </span>
          <span className={`font-display text-[11px] font-semibold tracking-[0.26em] mt-0.5 ${subColor}`}>
            CLIENT
          </span>
        </div>
      )}
    </div>
  );
};
